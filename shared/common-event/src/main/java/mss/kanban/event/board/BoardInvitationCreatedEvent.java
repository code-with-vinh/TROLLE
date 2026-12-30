package mss.kanban.event.board;

import java.time.OffsetDateTime;

/**
 * Event published when a user is invited to join a board.
 * Publisher: board-service
 * Consumer: notification-service
 */
public record BoardInvitationCreatedEvent(
    String id,
    String boardId,
    String boardTitle,
    String email,
    String role,
    String inviteToken,
    String invitedBy,
    OffsetDateTime expiresAt,
    OffsetDateTime occurredAt
) {}
