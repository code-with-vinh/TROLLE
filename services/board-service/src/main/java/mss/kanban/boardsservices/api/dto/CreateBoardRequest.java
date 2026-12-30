package mss.kanban.boardsservices.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateBoardRequest(
        @NotBlank @Size(max = 255) String title,
        String description,
        @Size(max = 20) String visibility,
        @Size(max = 20) String backgroundType,
        @Size(max = 500) String backgroundValue,
        @Size(max = 20) List<@Size(max = 100) String> seedColumns
) {
}
