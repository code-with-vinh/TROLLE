package mss.kanban.notificationservice.application.event;

import java.time.LocalDateTime;

public record TaskAssignedNotificationEvent(
        String assigneeId,
        String assignedById,
        String assignedByName,
        String taskTitle,
        String taskId,
        String boardId,
        LocalDateTime occurredAt
) {
}
