package mss.kanban.tasksservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateLabelRequest(
        @NotBlank String boardId,
        @NotBlank String name,
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$") String color
) {
}
