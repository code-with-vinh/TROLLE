package mss.kanban.tasksservice.application.usecase;

import lombok.RequiredArgsConstructor;
import mss.kanban.tasksservice.application.port.in.AnalyticsUseCase;
import mss.kanban.tasksservice.application.support.TaskAccessGuard;
import mss.kanban.tasksservice.domain.aggregate.Task;
import mss.kanban.tasksservice.domain.repository.TaskRepository;
import mss.kanban.tasksservice.dto.response.BoardAnalyticsResponse;
import mss.kanban.tasksservice.dto.response.BoardAnalyticsResponse.CategoryCount;
import mss.kanban.tasksservice.dto.response.BoardAnalyticsResponse.DailyCount;
import mss.kanban.common.security.RequiresBoardAccess;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AnalyticsUseCaseService implements AnalyticsUseCase {

    private static final int THROUGHPUT_DAYS = 14;

    private final TaskRepository taskRepository;
    private final TaskAccessGuard accessGuard;

    @Override
    @RequiresBoardAccess
    public BoardAnalyticsResponse getBoardAnalytics(String boardId, String actorId) {
        List<Task> tasks = taskRepository.findByBoardIdAndDeletedAtIsNullOrderByColumnIdAscPositionAsc(boardId);

        OffsetDateTime now = OffsetDateTime.now();
        long blocked = tasks.stream().filter(Task::isBlocked).count();
        long overdue = tasks.stream()
                .filter(t -> t.getDueDate() != null && t.getDueDate().isBefore(now))
                .count();
        long storyPoints = tasks.stream()
                .filter(t -> t.getStoryPoints() != null)
                .mapToLong(t -> t.getStoryPoints().longValue())
                .sum();

        return new BoardAnalyticsResponse(
                tasks.size(),
                blocked,
                overdue,
                storyPoints,
                buildThroughput(tasks, now.toLocalDate()),
                buildPriorityDistribution(tasks)
        );
    }

    private List<DailyCount> buildThroughput(List<Task> tasks, LocalDate today) {
        Map<LocalDate, Long> counts = new LinkedHashMap<>();
        for (int i = THROUGHPUT_DAYS - 1; i >= 0; i--) {
            counts.put(today.minusDays(i), 0L);
        }
        for (Task task : tasks) {
            if (task.getCreatedAt() == null) {
                continue;
            }
            LocalDate day = task.getCreatedAt().withOffsetSameInstant(ZoneOffset.UTC).toLocalDate();
            if (counts.containsKey(day)) {
                counts.merge(day, 1L, Long::sum);
            }
        }
        List<DailyCount> result = new ArrayList<>();
        counts.forEach((date, count) -> result.add(new DailyCount(date.toString(), count)));
        return result;
    }

    private List<CategoryCount> buildPriorityDistribution(List<Task> tasks) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (String priority : List.of("LOW", "MEDIUM", "HIGH", "URGENT")) {
            counts.put(priority, 0L);
        }
        for (Task task : tasks) {
            String priority = task.getPriority() == null ? "MEDIUM" : task.getPriority();
            counts.merge(priority, 1L, Long::sum);
        }
        List<CategoryCount> result = new ArrayList<>();
        counts.forEach((key, count) -> result.add(new CategoryCount(key, count)));
        return result;
    }
}
