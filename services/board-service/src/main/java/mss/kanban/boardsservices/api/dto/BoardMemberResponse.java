package mss.kanban.boardsservices.api.dto;

import java.time.OffsetDateTime;

public record BoardMemberResponse(
        String id,
        String boardId,
        String userId,
        String role,
        String joinMethod,
        String invitedBy,
        OffsetDateTime joinedAt
) {
}
