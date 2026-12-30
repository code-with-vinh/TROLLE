package mss.kanban.boardsservices.api.dto;

import jakarta.validation.constraints.Size;

public record UpdateColumnRequest(
        @Size(max = 255) String title,
        @Size(max = 20) String color,
        Integer wipLimit,
        Boolean isDoneColumn
) {
}
