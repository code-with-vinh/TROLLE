package mss.kanban.tasksservice.infrastructure.feign;

import lombok.extern.slf4j.Slf4j;
import mss.kanban.common.dto.ApiResponse;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class BoardServiceClientFallback implements BoardServiceClient {

    @Override
    public ApiResponse<BoardPermissionResponse> checkPermission(String boardId, String userId) {
        log.warn("Feign fallback triggered for checkPermission. boardId={}, userId={}", boardId, userId);
        return ApiResponse.success(new BoardPermissionResponse(boardId, userId, "NONE", false));
    }

    @Override
    public ApiResponse<Boolean> isPublicBoard(String boardId) {
        log.warn("Feign fallback triggered for isPublicBoard. boardId={}", boardId);
        return ApiResponse.success(false);
    }

    @Override
    public ApiResponse<Boolean> isDoneColumn(String boardId, String columnId) {
        log.warn("Feign fallback triggered for isDoneColumn. boardId={}, columnId={}", boardId, columnId);
        return ApiResponse.success(false);
    }
}
