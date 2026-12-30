package mss.kanban.event.task;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Event publish khi một Task được gán cho User.
 * Publisher: task-service
 * Consumers: notification-service, realtime-service
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskAssignedEvent {

    /** ID của Task được gán */
    private String taskId;

    /** Tiêu đề của Task (dùng cho nội dung thông báo) */
    private String taskTitle;

    /** ID của Board chứa Task (dùng để push WebSocket) */
    private String boardId;

    /** ID của User được gán */
    private String assigneeId;

    /** Tên của User được gán */
    private String assigneeName;

    /** ID của User thực hiện gán */
    private String assignedById;

    /** Tên của User thực hiện gán */
    private String assignedByName;

    /** Thời điểm xảy ra sự kiện */
    private LocalDateTime occurredAt;
}
