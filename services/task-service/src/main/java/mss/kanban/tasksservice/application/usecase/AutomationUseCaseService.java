package mss.kanban.tasksservice.application.usecase;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import mss.kanban.common.exception.ResourceNotFoundException;
import mss.kanban.tasksservice.application.port.in.AutomationUseCase;
import mss.kanban.tasksservice.application.support.TaskAccessGuard;
import mss.kanban.tasksservice.application.support.TaskTextUtils;
import mss.kanban.tasksservice.domain.entity.AutomationRule;
import mss.kanban.tasksservice.domain.repository.AutomationRuleRepository;
import mss.kanban.tasksservice.dto.request.CreateAutomationRuleRequest;
import mss.kanban.tasksservice.dto.request.UpdateAutomationRuleRequest;
import mss.kanban.tasksservice.dto.response.AutomationRuleResponse;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AutomationUseCaseService implements AutomationUseCase {

    private final AutomationRuleRepository ruleRepository;
    private final TaskAccessGuard accessGuard;

    @Override
    @Transactional
    public AutomationRuleResponse createRule(CreateAutomationRuleRequest request, String actorId) {
        String boardId = TaskTextUtils.trim(request.boardId());
        accessGuard.ensureBoardAccess(actorId, boardId);

        AutomationRule rule = new AutomationRule();
        rule.setBoardId(boardId);
        rule.setName(TaskTextUtils.requireText(request.name(), "Rule name is required."));
        rule.setTriggerType(request.triggerType());
        rule.setActionType(request.actionType());
        rule.setActive(request.active() == null || request.active());
        return toResponse(ruleRepository.save(rule));
    }

    @Override
    public List<AutomationRuleResponse> getRules(String boardId, String actorId) {
        accessGuard.ensureBoardAccess(actorId, boardId);
        return ruleRepository.findByBoardIdOrderByCreatedAtAsc(boardId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public AutomationRuleResponse updateRule(String ruleId, UpdateAutomationRuleRequest request, String actorId) {
        AutomationRule rule = findRule(ruleId);
        accessGuard.ensureBoardAccess(actorId, rule.getBoardId());

        if (StringUtils.hasText(request.name())) {
            rule.setName(TaskTextUtils.trim(request.name()));
        }
        if (StringUtils.hasText(request.triggerType())) {
            rule.setTriggerType(request.triggerType());
        }
        if (StringUtils.hasText(request.actionType())) {
            rule.setActionType(request.actionType());
        }
        if (request.active() != null) {
            rule.setActive(request.active());
        }
        return toResponse(ruleRepository.save(rule));
    }

    @Override
    @Transactional
    public void deleteRule(String ruleId, String actorId) {
        AutomationRule rule = findRule(ruleId);
        accessGuard.ensureBoardAccess(actorId, rule.getBoardId());
        ruleRepository.delete(rule);
    }

    private AutomationRule findRule(String ruleId) {
        return ruleRepository.findById(ruleId)
                .orElseThrow(() -> new ResourceNotFoundException("Automation rule not found: " + ruleId));
    }

    private AutomationRuleResponse toResponse(AutomationRule rule) {
        return new AutomationRuleResponse(
                rule.getId(),
                rule.getBoardId(),
                rule.getName(),
                rule.getTriggerType(),
                rule.getActionType(),
                rule.isActive(),
                rule.getCreatedAt());
    }
}
