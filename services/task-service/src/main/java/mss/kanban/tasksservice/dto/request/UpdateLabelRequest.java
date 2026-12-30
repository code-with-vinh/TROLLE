package mss.kanban.tasksservice.dto.request;

import jakarta.validation.constraints.Pattern;

public record UpdateLabelRequest(
        String name,
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$") String color
) {
}
