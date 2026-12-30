package mss.kanban.tasksservice.dto.response;

import java.util.List;

/** Aggregated, read-only analytics for a board, computed from its (non-deleted) tasks. */
public record BoardAnalyticsResponse(
        long totalTasks,
        long blockedTasks,
        long overdueTasks,
        long totalStoryPoints,
        List<DailyCount> throughput,
        List<CategoryCount> priorityDistribution
) {
    public record DailyCount(String date, long count) {
    }

    public record CategoryCount(String key, long count) {
    }
}
