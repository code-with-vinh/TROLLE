package mss.kanban.boardsservices.application.dto;

import mss.kanban.boardsservices.domain.entity.KanbanColumn;

import java.time.OffsetDateTime;

public record ColumnResult(
        String id,
        String boardId,
        String title,
        String position,
        String color,
        Integer wipLimit,
        boolean isDoneColumn,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static ColumnResult from(KanbanColumn column) {
        return new ColumnResult(
                column.getId(),
                column.getBoardId(),
                column.getTitle(),
                column.getPosition(),
                column.getColor(),
                column.getWipLimit(),
                column.isDoneColumn(),
                column.getCreatedAt(),
                column.getUpdatedAt()
        );
    }
}
