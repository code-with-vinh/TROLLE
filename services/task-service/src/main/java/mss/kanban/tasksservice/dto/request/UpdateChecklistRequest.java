package mss.kanban.tasksservice.dto.request;

import java.time.OffsetDateTime;

public record UpdateChecklistRequest(
        String title,
        Boolean done,
        String assigneeId,
        OffsetDateTime dueDate
) {
}
