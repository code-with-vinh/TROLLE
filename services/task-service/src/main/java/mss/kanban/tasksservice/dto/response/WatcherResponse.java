package mss.kanban.tasksservice.dto.response;

import java.time.OffsetDateTime;

public record WatcherResponse(String taskId, String userId, OffsetDateTime watchedAt) {
}
