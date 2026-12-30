package mss.kanban.tasksservice.dto.request;

import jakarta.validation.constraints.NotBlank;

import java.time.OffsetDateTime;

public record CreateChecklistRequest(
        @NotBlank String title,
        String assigneeId,
        OffsetDateTime dueDate
) {
}
