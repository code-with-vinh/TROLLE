package mss.kanban.tasksservice.dto.response;

import java.time.OffsetDateTime;
import java.util.Map;

public record ActivityResponse(
        String id,
        String taskId,
        String boardId,
        String actorId,
        String actorName,
        String action,
        Map<String, Object> oldValue,
        Map<String, Object> newValue,
        OffsetDateTime occurredAt
) {
}
