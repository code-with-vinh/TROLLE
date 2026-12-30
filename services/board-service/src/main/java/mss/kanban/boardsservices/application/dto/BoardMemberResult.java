package mss.kanban.boardsservices.application.dto;

import mss.kanban.boardsservices.domain.entity.BoardMember;

import java.time.OffsetDateTime;

public record BoardMemberResult(
        String id,
        String boardId,
        String userId,
        String role,
        String joinMethod,
        String invitedBy,
        OffsetDateTime joinedAt
) {
    public static BoardMemberResult from(BoardMember member) {
        return new BoardMemberResult(
                member.getId(),
                member.getBoardId(),
                member.getUserId(),
                member.getRole(),
                member.getJoinMethod(),
                member.getInvitedBy(),
                member.getJoinedAt()
        );
    }
}
