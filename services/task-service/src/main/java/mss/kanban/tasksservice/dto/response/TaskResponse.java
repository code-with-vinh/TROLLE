package mss.kanban.tasksservice.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record TaskResponse(
        String id,
        String boardId,
        String columnId,
        String title,
        String description,
        String position,
        String priority,
        OffsetDateTime startDate,
        OffsetDateTime dueDate,
        BigDecimal estimatedHours,
        BigDecimal actualHours,
        String assigneeId,
        String createdBy,
        Short storyPoints,
        boolean blocked,
        String blockedReason,
        OffsetDateTime deletedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        List<LabelResponse> labels,
        long checklistDone,
        long checklistTotal,
        long watcherCount
) {
}
