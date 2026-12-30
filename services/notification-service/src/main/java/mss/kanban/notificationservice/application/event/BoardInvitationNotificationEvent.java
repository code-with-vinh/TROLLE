package mss.kanban.notificationservice.application.event;

public record BoardInvitationNotificationEvent(
        String invitationId,
        String boardId,
        String boardTitle,
        String email,
        String role,
        String inviteToken,
        String invitedBy
) {
}
