package mss.kanban.boardsservices.api.dto;

import java.time.OffsetDateTime;

public record BoardResponse(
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
}
