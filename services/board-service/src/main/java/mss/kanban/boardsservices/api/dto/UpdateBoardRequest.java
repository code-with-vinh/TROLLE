package mss.kanban.boardsservices.api.dto;

import jakarta.validation.constraints.Size;

public record UpdateBoardRequest(
        @Size(max = 255) String title,
        String description,
        @Size(max = 20) String visibility,
        @Size(max = 20) String backgroundType,
        @Size(max = 500) String backgroundValue
) {
}
