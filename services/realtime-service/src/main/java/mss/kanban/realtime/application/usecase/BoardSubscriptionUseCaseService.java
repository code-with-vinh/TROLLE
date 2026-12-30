package mss.kanban.realtime.application.usecase;

import lombok.RequiredArgsConstructor;
import mss.kanban.realtime.application.port.out.BoardAccessPort;
import mss.kanban.realtime.domain.service.RealtimeEventPolicy;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BoardSubscriptionUseCaseService implements BoardSubscriptionUseCase {

    private final BoardAccessPort boardAccessPort;

    @Override
    public boolean canSubscribeToBoard(String userId, String boardId) {
        String normalizedUserId = RealtimeEventPolicy.normalizeId(userId);
        String normalizedBoardId = RealtimeEventPolicy.normalizeId(boardId);
        if (!RealtimeEventPolicy.hasUserRoute(normalizedUserId) || !RealtimeEventPolicy.hasBoardRoute(normalizedBoardId)) {
            return false;
        }
        return boardAccessPort.canViewBoard(normalizedUserId, normalizedBoardId);
    }
}
