package mss.kanban.tasksservice.infrastructure.board;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mss.kanban.common.dto.ApiResponse;
import mss.kanban.tasksservice.application.port.out.BoardAccessPort;
import mss.kanban.tasksservice.config.TaskProperties;
import mss.kanban.tasksservice.infrastructure.feign.BoardServiceClient;
import mss.kanban.tasksservice.infrastructure.feign.BoardPermissionResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
@RequiredArgsConstructor
public class BoardAccessHttpAdapter implements BoardAccessPort {

    private final TaskProperties properties;
    private final BoardServiceClient boardServiceClient;

    @Override
    public boolean canViewBoard(String userId, String boardId) {
        if (!properties.getBoard().isEnforceBoardPermission()) {
            return true;
        }
        if (!StringUtils.hasText(userId) || !StringUtils.hasText(boardId)) {
            return false;
        }

        try {
            ApiResponse<BoardPermissionResponse> response = boardServiceClient.checkPermission(boardId, userId);
            return response != null && response.getData() != null && response.getData().allowed();
        } catch (Exception ex) {
            log.warn("Failed to verify board permission via Feign. boardId={}, userId={}, error={}",
                    boardId, userId, ex.getMessage());
            return false;
        }
    }

    @Override
    public boolean isBoardAdmin(String userId, String boardId) {
        if (!properties.getBoard().isEnforceBoardPermission()) {
            return true;
        }
        if (!StringUtils.hasText(userId) || !StringUtils.hasText(boardId)) {
            return false;
        }
        try {
            ApiResponse<BoardPermissionResponse> response = boardServiceClient.checkPermission(boardId, userId);
            if (response == null || response.getData() == null) {
                return false;
            }
            String role = response.getData().role();
            return "OWNER".equals(role) || "ADMIN".equals(role);
        } catch (Exception ex) {
            log.warn("Failed to verify board admin via Feign. boardId={}, userId={}, error={}",
                    boardId, userId, ex.getMessage());
            return false;
        }
    }

    @Override
    public boolean isDoneColumn(String boardId, String columnId) {
        if (!StringUtils.hasText(boardId) || !StringUtils.hasText(columnId)) {
            return false;
        }
        try {
            ApiResponse<Boolean> response = boardServiceClient.isDoneColumn(boardId, columnId);
            return response != null && Boolean.TRUE.equals(response.getData());
        } catch (Exception ex) {
            log.warn("Failed to verify done column via Feign. boardId={}, columnId={}, error={}", boardId, columnId, ex.getMessage());
            return false;
        }
    }

    @Override
    public boolean isPublicBoard(String boardId) {
        if (!StringUtils.hasText(boardId)) {
            return false;
        }
        try {
            ApiResponse<Boolean> response = boardServiceClient.isPublicBoard(boardId);
            return response != null && Boolean.TRUE.equals(response.getData());
        } catch (Exception ex) {
            log.warn("Failed to verify public board via Feign. boardId={}, error={}", boardId, ex.getMessage());
            return false;
        }
    }
}
