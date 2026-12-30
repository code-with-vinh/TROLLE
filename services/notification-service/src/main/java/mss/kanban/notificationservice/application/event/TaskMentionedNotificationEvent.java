package mss.kanban.notificationservice.application.event;

public record TaskMentionedNotificationEvent(
        String mentionedUserId,
        String mentionedByUserId,
        String mentionedByUserName,
        String taskTitle,
        String commentId,
        String commentContent,
        String boardId
) {
}
