package mss.kanban.realtime.application.port.out;

import mss.kanban.realtime.domain.model.RealtimeMessage;

public interface RealtimeMessagePublisher {

    void broadcastToBoard(String boardId, RealtimeMessage message);

    void sendToUser(String userId, RealtimeMessage message);
}
