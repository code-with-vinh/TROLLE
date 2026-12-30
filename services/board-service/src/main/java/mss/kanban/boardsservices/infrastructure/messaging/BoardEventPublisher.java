package mss.kanban.boardsservices.infrastructure.messaging;

import lombok.RequiredArgsConstructor;
import mss.kanban.boardsservices.application.port.out.BoardEventPublisherPort;
import mss.kanban.event.board.BoardUpdatedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
public class BoardEventPublisher implements BoardEventPublisherPort {

    private final RabbitTemplate rabbitTemplate;

    @Override
    public void publishBoardUpdated(String boardId, String updatedBy, String changeType) {
        var event = new BoardUpdatedEvent(boardId, updatedBy, changeType, OffsetDateTime.now());
        rabbitTemplate.convertAndSend(
            BoardRabbitMQConfig.BOARD_EVENTS_EXCHANGE,
            BoardRabbitMQConfig.BOARD_UPDATED_ROUTING_KEY,
            event
        );
    }

    @Override
    public void publishBoardInvitationCreated(mss.kanban.event.board.BoardInvitationCreatedEvent event) {
        rabbitTemplate.convertAndSend(
            BoardRabbitMQConfig.BOARD_EVENTS_EXCHANGE,
            BoardRabbitMQConfig.BOARD_INVITATION_CREATED_ROUTING_KEY,
            event
        );
    }
}
