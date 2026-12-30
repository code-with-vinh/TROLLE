package mss.kanban.boardsservices.api.dto;

import java.time.OffsetDateTime;

public record ColumnResponse(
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
}
