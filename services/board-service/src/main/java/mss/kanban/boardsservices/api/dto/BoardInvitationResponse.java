package mss.kanban.boardsservices.api.dto;

import java.time.OffsetDateTime;

public record BoardInvitationResponse(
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
}
