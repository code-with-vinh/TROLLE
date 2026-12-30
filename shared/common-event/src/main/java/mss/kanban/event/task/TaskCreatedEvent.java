package mss.kanban.event.task;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Event publish khi một Task mới được tạo.
 * Publisher: task-service
 * Consumers: realtime-service
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskCreatedEvent {

    private String taskId;
    private String taskTitle;
    private String boardId;
    private String columnId;
    private String columnName;
    private String createdById;
    private String createdByName;
    private LocalDateTime occurredAt;
}
