package mss.kanban.boardsservices.application.dto;

import mss.kanban.boardsservices.domain.entity.BoardInvitation;

import java.time.OffsetDateTime;

public record BoardInvitationResult(
        String id,
        String boardId,
        String email,
        String role,
        String status,
        String invitedBy,
        OffsetDateTime expiresAt,
        OffsetDateTime createdAt,
        String token
) {
    public static BoardInvitationResult from(BoardInvitation invitation) {
        return from(invitation, null);
    }

    public static BoardInvitationResult from(BoardInvitation invitation, String rawToken) {
        return new BoardInvitationResult(
                invitation.getId(),
                invitation.getBoardId(),
                invitation.getEmail(),
                invitation.getRole(),
                invitation.getStatus(),
                invitation.getInvitedBy(),
                invitation.getExpiresAt(),
                invitation.getCreatedAt(),
                rawToken
        );
    }
}
