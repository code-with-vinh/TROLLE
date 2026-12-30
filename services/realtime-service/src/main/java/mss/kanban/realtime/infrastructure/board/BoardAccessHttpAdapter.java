package mss.kanban.realtime.infrastructure.board;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mss.kanban.common.dto.ApiResponse;
import mss.kanban.realtime.application.port.out.BoardAccessPort;
import mss.kanban.realtime.config.RealtimeProperties;
import mss.kanban.realtime.infrastructure.feign.BoardServiceClient;
import mss.kanban.realtime.infrastructure.feign.BoardPermissionResponse;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BoardAccessHttpAdapter implements BoardAccessPort {

    private final RealtimeProperties properties;
    private final BoardServiceClient boardServiceClient;

    @Override
    public boolean canViewBoard(String userId, String boardId) {
        if (!properties.getBoard().isEnforceSubscriptionPermission()) {
            return true;
        }

        try {
            ApiResponse<BoardPermissionResponse> response = boardServiceClient.checkPermission(boardId, userId);
            return response != null && response.getData() != null && response.getData().allowed();
        } catch (Exception ex) {
            log.warn("Failed to verify board subscription permission via Feign. boardId={}, userId={}, error={}",
                    boardId, userId, ex.getMessage());
            return false;
        }
    }
}
