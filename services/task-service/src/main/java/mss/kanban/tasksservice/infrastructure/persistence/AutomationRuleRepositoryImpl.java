package mss.kanban.tasksservice.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.tasksservice.domain.entity.AutomationRule;
import mss.kanban.tasksservice.domain.repository.AutomationRuleRepository;
import mss.kanban.tasksservice.infrastructure.persistence.entity.AutomationRuleJpaEntity;
import mss.kanban.tasksservice.infrastructure.persistence.repository.SpringDataAutomationRuleRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class AutomationRuleRepositoryImpl implements AutomationRuleRepository {

    private final SpringDataAutomationRuleRepository delegate;

    @Override
    public AutomationRule save(AutomationRule rule) {
        return toDomain(delegate.save(toJpa(rule)));
    }

    @Override
    public List<AutomationRule> findByBoardIdOrderByCreatedAtAsc(String boardId) {
        return delegate.findByBoardIdOrderByCreatedAtAsc(boardId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<AutomationRule> findByBoardIdAndTriggerTypeAndActiveIsTrue(String boardId, String triggerType) {
        return delegate.findByBoardIdAndTriggerTypeAndActiveIsTrue(boardId, triggerType).stream()
                .map(this::toDomain).toList();
    }

    @Override
    public Optional<AutomationRule> findById(String id) {
        return delegate.findById(id).map(this::toDomain);
    }

    @Override
    public void delete(AutomationRule rule) {
        delegate.deleteById(rule.getId());
    }

    private AutomationRuleJpaEntity toJpa(AutomationRule source) {
        AutomationRuleJpaEntity target = new AutomationRuleJpaEntity();
        target.setId(source.getId());
        target.setBoardId(source.getBoardId());
        target.setName(source.getName());
        target.setTriggerType(source.getTriggerType());
        target.setActionType(source.getActionType());
        target.setActive(source.isActive());
        target.setCreatedAt(source.getCreatedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        return target;
    }

    private AutomationRule toDomain(AutomationRuleJpaEntity source) {
        AutomationRule target = new AutomationRule();
        target.setId(source.getId());
        target.setBoardId(source.getBoardId());
        target.setName(source.getName());
        target.setTriggerType(source.getTriggerType());
        target.setActionType(source.getActionType());
        target.setActive(source.isActive());
        target.setCreatedAt(source.getCreatedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        return target;
    }
}
