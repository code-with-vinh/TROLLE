package mss.kanban.tasksservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateAutomationRuleRequest(
        @NotBlank String boardId,
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Pattern(regexp = "TASK_CREATED|TASK_MOVED_TO_DONE") String triggerType,
        @NotBlank @Pattern(regexp = "ASSIGN_TO_CREATOR|COMPLETE_CHECKLIST") String actionType,
        Boolean active
) {
}
