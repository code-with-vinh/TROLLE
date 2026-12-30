package mss.kanban.realtime.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "kanban.topic";

    public static final String QUEUE_TASK_ASSIGNED  = "task.assigned.realtime";
    public static final String QUEUE_TASK_MENTIONED = "task.mentioned.realtime";
    public static final String QUEUE_TASK_MOVED     = "task.moved.realtime";
    public static final String QUEUE_TASK_CREATED   = "task.created.realtime";

    @Bean
    public TopicExchange kanbanExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue taskAssignedQueue() { return new Queue(QUEUE_TASK_ASSIGNED, true); }

    @Bean
    public Queue taskMentionedQueue() { return new Queue(QUEUE_TASK_MENTIONED, true); }

    @Bean
    public Queue taskMovedQueue() { return new Queue(QUEUE_TASK_MOVED, true); }

    @Bean
    public Queue taskCreatedQueue() { return new Queue(QUEUE_TASK_CREATED, true); }

    @Bean
    public Binding bindingTaskAssigned(
            @Qualifier("taskAssignedQueue") Queue taskAssignedQueue,
            TopicExchange kanbanExchange
    ) {
        return BindingBuilder.bind(taskAssignedQueue).to(kanbanExchange).with("task.assigned");
    }

    @Bean
    public Binding bindingTaskMentioned(
            @Qualifier("taskMentionedQueue") Queue taskMentionedQueue,
            TopicExchange kanbanExchange
    ) {
        return BindingBuilder.bind(taskMentionedQueue).to(kanbanExchange).with("task.mentioned");
    }

    @Bean
    public Binding bindingTaskMoved(
            @Qualifier("taskMovedQueue") Queue taskMovedQueue,
            TopicExchange kanbanExchange
    ) {
        return BindingBuilder.bind(taskMovedQueue).to(kanbanExchange).with("task.moved");
    }

    @Bean
    public Binding bindingTaskCreated(
            @Qualifier("taskCreatedQueue") Queue taskCreatedQueue,
            TopicExchange kanbanExchange
    ) {
        return BindingBuilder.bind(taskCreatedQueue).to(kanbanExchange).with("task.created");
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }
}
