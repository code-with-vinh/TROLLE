package mss.kanban.tasksservice.infrastructure.messaging;

import lombok.RequiredArgsConstructor;
import mss.kanban.tasksservice.application.port.out.TaskEventPublisherPort;
import mss.kanban.tasksservice.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RabbitTaskEventPublisherAdapter implements TaskEventPublisherPort {

    private final RabbitTemplate rabbitTemplate;

    @Override
    public void publishTaskCreated(Object event) {
        publish(RabbitMQConfig.ROUTING_TASK_CREATED, event);
    }

    @Override
    public void publishTaskMoved(Object event) {
        publish(RabbitMQConfig.ROUTING_TASK_MOVED, event);
    }

    @Override
    public void publishTaskAssigned(Object event) {
        publish(RabbitMQConfig.ROUTING_TASK_ASSIGNED, event);
    }

    @Override
    public void publishTaskMentioned(Object event) {
        publish(RabbitMQConfig.ROUTING_TASK_MENTIONED, event);
    }

    private void publish(String routingKey, Object event) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, routingKey, event);
    }
}
