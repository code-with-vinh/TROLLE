package mss.kanban.tasksservice.dto.request;

import jakarta.validation.constraints.PositiveOrZero;

public record ReorderChecklistRequest(@PositiveOrZero Integer position) {
}
