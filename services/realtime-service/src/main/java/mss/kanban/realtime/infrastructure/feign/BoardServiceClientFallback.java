package mss.kanban.realtime.infrastructure.feign;

import lombok.extern.slf4j.Slf4j;
import mss.kanban.common.dto.ApiResponse;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class BoardServiceClientFallback implements BoardServiceClient {

    @Override
    public ApiResponse<BoardPermissionResponse> checkPermission(String boardId, String userId) {
        log.warn("Feign fallback triggered for checkPermission in realtime-service. boardId={}, userId={}", boardId, userId);
        return ApiResponse.success(new BoardPermissionResponse(boardId, userId, "NONE", false));
    }
}
