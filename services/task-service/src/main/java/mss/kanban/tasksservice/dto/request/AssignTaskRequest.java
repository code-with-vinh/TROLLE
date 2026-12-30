package mss.kanban.tasksservice.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AssignTaskRequest(@NotBlank String assigneeId, String assigneeName) {
}
