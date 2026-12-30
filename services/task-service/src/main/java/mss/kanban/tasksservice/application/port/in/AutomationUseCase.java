package mss.kanban.tasksservice.application.port.in;

import mss.kanban.tasksservice.dto.request.CreateAutomationRuleRequest;
import mss.kanban.tasksservice.dto.request.UpdateAutomationRuleRequest;
import mss.kanban.tasksservice.dto.response.AutomationRuleResponse;

import java.util.List;

public interface AutomationUseCase {

    AutomationRuleResponse createRule(CreateAutomationRuleRequest request, String actorId);

    List<AutomationRuleResponse> getRules(String boardId, String actorId);

    AutomationRuleResponse updateRule(String ruleId, UpdateAutomationRuleRequest request, String actorId);

    void deleteRule(String ruleId, String actorId);
}
