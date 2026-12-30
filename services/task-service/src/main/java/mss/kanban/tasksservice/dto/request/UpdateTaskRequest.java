package mss.kanban.tasksservice.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record UpdateTaskRequest(
        String title,
        String description,
        @Pattern(regexp = "NONE|LOW|MEDIUM|HIGH|URGENT") String priority,
        OffsetDateTime startDate,
        OffsetDateTime dueDate,
        @PositiveOrZero BigDecimal estimatedHours,
        @PositiveOrZero BigDecimal actualHours,
        @PositiveOrZero Short storyPoints,
        Boolean blocked,
        String blockedReason
) {
}
