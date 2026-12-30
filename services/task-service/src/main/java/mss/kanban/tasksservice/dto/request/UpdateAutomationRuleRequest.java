package mss.kanban.tasksservice.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateAutomationRuleRequest(
        @Size(max = 150) String name,
        @Pattern(regexp = "TASK_CREATED|TASK_MOVED_TO_DONE") String triggerType,
        @Pattern(regexp = "ASSIGN_TO_CREATOR|COMPLETE_CHECKLIST") String actionType,
        Boolean active
) {
}
