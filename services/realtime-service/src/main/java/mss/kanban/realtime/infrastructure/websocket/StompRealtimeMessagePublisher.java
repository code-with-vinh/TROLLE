package mss.kanban.realtime.infrastructure.websocket;

import lombok.RequiredArgsConstructor;
import mss.kanban.realtime.application.port.out.RealtimeMessagePublisher;
import mss.kanban.realtime.domain.model.RealtimeMessage;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StompRealtimeMessagePublisher implements RealtimeMessagePublisher {

    private static final String BOARD_TOPIC_PREFIX = "/topic/board/";
    private static final String USER_NOTIFICATION_QUEUE = "/queue/notifications";

    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public void broadcastToBoard(String boardId, RealtimeMessage message) {
        messagingTemplate.convertAndSend(BOARD_TOPIC_PREFIX + boardId, message);
    }

    @Override
    public void sendToUser(String userId, RealtimeMessage message) {
        messagingTemplate.convertAndSendToUser(userId, USER_NOTIFICATION_QUEUE, message);
    }
}
