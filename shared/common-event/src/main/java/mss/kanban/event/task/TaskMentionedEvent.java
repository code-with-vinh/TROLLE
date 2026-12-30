package mss.kanban.event.task;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Event publish khi một User bị @mention trong Comment.
 * Publisher: task-service
 * Consumers: notification-service, realtime-service
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskMentionedEvent {

    private String taskId;
    private String taskTitle;
    private String boardId;
    private String commentId;
    private String commentContent;
    private String mentionedUserId;
    private String mentionedUserName;
    private String mentionedByUserId;
    private String mentionedByUserName;
    private LocalDateTime occurredAt;
}
