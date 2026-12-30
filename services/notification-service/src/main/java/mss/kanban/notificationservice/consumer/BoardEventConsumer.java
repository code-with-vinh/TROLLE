package mss.kanban.notificationservice.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mss.kanban.event.board.BoardInvitationCreatedEvent;
import mss.kanban.notificationservice.application.event.BoardInvitationNotificationEvent;
import mss.kanban.notificationservice.application.usecase.NotificationEventService;
import mss.kanban.notificationservice.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumes board events, specifically invitations.
 *
 * <p>Dịch hợp đồng trên dây của board-service sang DTO nội bộ, giống cách
 * {@link TaskEventConsumer} làm — tầng application không phụ thuộc vào
 * {@code common-event} nữa.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BoardEventConsumer {

    private final NotificationEventService notificationEventService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_BOARD_INVITATION)
    public void onBoardInvitationCreated(BoardInvitationCreatedEvent event) {
        log.info("Received BoardInvitationCreatedEvent: boardId={}, email={}", event.boardId(), event.email());
        notificationEventService.onBoardInvitationCreated(new BoardInvitationNotificationEvent(
                event.id(),
                event.boardId(),
                event.boardTitle(),
                event.email(),
                event.role(),
                event.inviteToken(),
                event.invitedBy()));
    }
}
