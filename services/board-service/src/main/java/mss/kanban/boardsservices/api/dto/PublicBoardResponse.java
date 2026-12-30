package mss.kanban.boardsservices.api.dto;

import java.util.List;

public record PublicBoardResponse(
        String id,
        String title,
        String description,
        String visibility,
        String backgroundType,
        String backgroundValue,
        String ownerId,
        List<ColumnResponse> columns
) {
}
