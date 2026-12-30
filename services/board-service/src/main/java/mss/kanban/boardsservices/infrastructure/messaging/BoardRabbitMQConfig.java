package mss.kanban.boardsservices.infrastructure.messaging;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BoardRabbitMQConfig {

    public static final String BOARD_EVENTS_EXCHANGE = "kanban.board.events";
    public static final String BOARD_UPDATED_ROUTING_KEY = "board.updated";
    public static final String BOARD_INVITATION_CREATED_ROUTING_KEY = "board.invitation.created";

    @Bean
    public TopicExchange boardEventsExchange() {
        return new TopicExchange(BOARD_EVENTS_EXCHANGE, true, false);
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
