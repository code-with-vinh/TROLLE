package mss.kanban.tasksservice.dto.response;

import java.time.OffsetDateTime;

public record ChecklistResponse(
        String id,
        String taskId,
        String title,
        boolean done,
        Integer position,
        String assigneeId,
        OffsetDateTime dueDate,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
