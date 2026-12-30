package mss.kanban.tasksservice.dto.response;

import java.time.OffsetDateTime;
import java.util.List;

public record CustomFieldResponse(
        String id,
        String boardId,
        String name,
        String type,
        List<String> options,
        boolean showOnCard,
        int position,
        OffsetDateTime createdAt
) {
}
