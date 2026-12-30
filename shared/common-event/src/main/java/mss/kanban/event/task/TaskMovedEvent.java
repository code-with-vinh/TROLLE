package mss.kanban.event.task;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Event publish khi Task bị di chuyển sang Column khác.
 * Publisher: task-service
 * Consumers: realtime-service (push WebSocket cập nhật Kanban board)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskMovedEvent {

    private String taskId;
    private String taskTitle;
    private String boardId;
    private String fromColumnId;
    private String fromColumnName;
    private String toColumnId;
    private String toColumnName;
    private String movedById;
    private String movedByName;
    private LocalDateTime occurredAt;
}
