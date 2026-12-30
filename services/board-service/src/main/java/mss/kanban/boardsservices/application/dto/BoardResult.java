package mss.kanban.boardsservices.application.dto;

import mss.kanban.boardsservices.domain.aggregate.Board;

import java.time.OffsetDateTime;

public record BoardResult(
        String id,
        String title,
        String description,
        String boardCode,
        String visibility,
        String ownerId,
        String backgroundType,
        String backgroundValue,
        String defaultAssigneeId,
        boolean archived,
        OffsetDateTime archivedAt,
        String archivedBy,
        boolean favorite,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static BoardResult from(Board board) {
        return from(board, false);
    }

    public static BoardResult from(Board board, boolean favorite) {
        return new BoardResult(
                board.getId(),
                board.getTitle(),
                board.getDescription(),
                board.getBoardCode(),
                board.getVisibility(),
                board.getOwnerId(),
                board.getBackgroundType(),
                board.getBackgroundValue(),
                board.getDefaultAssigneeId(),
                board.isArchived(),
                board.getArchivedAt(),
                board.getArchivedBy(),
                favorite,
                board.getCreatedAt(),
                board.getUpdatedAt()
        );
    }
}
