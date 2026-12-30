package mss.kanban.realtime.infrastructure.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mss.kanban.event.task.TaskAssignedEvent;
import mss.kanban.event.task.TaskCreatedEvent;
import mss.kanban.event.task.TaskMentionedEvent;
import mss.kanban.event.task.TaskMovedEvent;
import mss.kanban.realtime.application.usecase.RealtimeEventUseCase;
import mss.kanban.realtime.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;

@Slf4j
@Component
@RequiredArgsConstructor
public class RealtimeEventConsumer {

    private final RealtimeEventUseCase realtimeEventUseCase;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_TASK_CREATED)
    public void handleTaskCreated(TaskCreatedEvent event) {
        log.info("Received TaskCreatedEvent. taskId={}, boardId={}", event.getTaskId(), event.getBoardId());
        realtimeEventUseCase.publishTaskCreated(event);
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_TASK_MOVED)
    public void handleTaskMoved(TaskMovedEvent event) {
        log.info("Received TaskMovedEvent. taskId={}, boardId={}", event.getTaskId(), event.getBoardId());
        realtimeEventUseCase.publishTaskMoved(event);
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_TASK_ASSIGNED)
    public void handleTaskAssigned(TaskAssignedEvent event) {
        log.info("Received TaskAssignedEvent. taskId={}, boardId={}, assigneeId={}",
                event.getTaskId(), event.getBoardId(), event.getAssigneeId());
        realtimeEventUseCase.publishTaskAssigned(event);
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_TASK_MENTIONED)
    public void handleTaskMentioned(TaskMentionedEvent event) {
        log.info("Received TaskMentionedEvent. taskId={}, boardId={}, mentionedUserId={}",
                event.getTaskId(), event.getBoardId(), event.getMentionedUserId());
        realtimeEventUseCase.publishTaskMentioned(event);
    }

    @RabbitListener(
        bindings = @QueueBinding(
            value = @Queue(name = "realtime.board.events", durable = "true"),
            exchange = @Exchange(name = "kanban.board.events", type = "topic"),
            key = "board.*"
        )
    )
    public void handleBoardEvent(mss.kanban.event.board.BoardUpdatedEvent event) {
        log.info("Received BoardUpdatedEvent. boardId={}, changeType={}", event.boardId(), event.changeType());
        realtimeEventUseCase.publishBoardUpdated(event);
    }
}
