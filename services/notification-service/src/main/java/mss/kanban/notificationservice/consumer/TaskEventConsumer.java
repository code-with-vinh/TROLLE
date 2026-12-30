package mss.kanban.notificationservice.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mss.kanban.event.task.TaskAssignedEvent;
import mss.kanban.event.task.TaskMentionedEvent;
import mss.kanban.notificationservice.application.event.TaskAssignedNotificationEvent;
import mss.kanban.notificationservice.application.event.TaskMentionedNotificationEvent;
import mss.kanban.notificationservice.application.usecase.NotificationEventService;
import mss.kanban.notificationservice.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumes strongly-typed task events from common-event (same contract as realtime-service)
 * instead of untyped {@code Map<String,Object>} payloads.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TaskEventConsumer {

    private final NotificationEventService notificationEventService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_TASK_ASSIGNED)
    public void onTaskAssigned(TaskAssignedEvent event) {
        log.info("Received TaskAssignedEvent: taskId={}, assigneeId={}", event.getTaskId(), event.getAssigneeId());
        notificationEventService.onTaskAssigned(new TaskAssignedNotificationEvent(
                event.getAssigneeId(),
                event.getAssignedById(),
                event.getAssignedByName(),
                event.getTaskTitle(),
                event.getTaskId(),
                event.getBoardId(),
                event.getOccurredAt()));
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_TASK_MENTIONED)
    public void onTaskMentioned(TaskMentionedEvent event) {
        log.info("Received TaskMentionedEvent: taskId={}, mentionedUserId={}", event.getTaskId(), event.getMentionedUserId());
        notificationEventService.onTaskMentioned(new TaskMentionedNotificationEvent(
                event.getMentionedUserId(),
                event.getMentionedByUserId(),
                event.getMentionedByUserName(),
                event.getTaskTitle(),
                event.getCommentId(),
                event.getCommentContent(),
                event.getBoardId()));
    }
}
