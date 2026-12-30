package mss.kanban.notificationservice.domain.aggregate;

public class NotificationFactory {

    public static final String TYPE_TASK_ASSIGNED = "TASK_ASSIGNED";
    public static final String TYPE_USER_MENTIONED = "USER_MENTIONED";

    public Notification fromTaskAssigned(
            String assigneeId,
            String assignedById,
            String assignedByName,
            String taskTitle,
            String taskId,
            String boardId
    ) {
        Notification notification = new Notification();
        notification.setRecipientId(assigneeId);
        notification.setActorId(assignedById);
        notification.setActorName(assignedByName);
        notification.setType(TYPE_TASK_ASSIGNED);
        notification.setTitle(title(assignedByName, "da giao cho ban", taskTitle));
        notification.setRefType("TASK");
        notification.setRefId(taskId);
        notification.setRefBoardId(boardId);
        return notification;
    }

    public Notification fromTaskMentioned(
            String mentionedUserId,
            String mentionedByUserId,
            String mentionedByUserName,
            String taskTitle,
            String commentId,
            String commentContent,
            String boardId
    ) {
        Notification notification = new Notification();
        notification.setRecipientId(mentionedUserId);
        notification.setActorId(mentionedByUserId);
        notification.setActorName(mentionedByUserName);
        notification.setType(TYPE_USER_MENTIONED);
        notification.setTitle(title(mentionedByUserName, "da nhac den ban trong binh luan", taskTitle));
        notification.setMessage(commentContent);
        notification.setRefType("COMMENT");
        notification.setRefId(commentId);
        notification.setRefBoardId(boardId);
        return notification;
    }

    private static String title(String actorName, String verb, String taskTitle) {
        String who = hasText(actorName) ? actorName : "Ai do";
        String what = hasText(taskTitle) ? ": " + taskTitle : "";
        return who + " " + verb + what;
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
