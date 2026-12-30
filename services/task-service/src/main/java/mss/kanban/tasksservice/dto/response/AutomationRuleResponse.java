package mss.kanban.tasksservice.dto.response;

import java.time.OffsetDateTime;

public record AutomationRuleResponse(
        String id,
        String boardId,
        String name,
        String triggerType,
        String actionType,
        boolean active,
        OffsetDateTime createdAt
) {
}
