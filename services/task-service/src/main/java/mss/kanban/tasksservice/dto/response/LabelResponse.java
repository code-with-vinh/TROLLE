package mss.kanban.tasksservice.dto.response;

import java.time.OffsetDateTime;

public record LabelResponse(String id, String boardId, String name, String color, OffsetDateTime createdAt) {
}
