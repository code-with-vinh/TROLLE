package mss.kanban.notificationservice.infrastructure.feign;

import lombok.extern.slf4j.Slf4j;
import mss.kanban.common.dto.ApiResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class UserServiceClientFallback implements UserServiceClient {

    @Override
    public ApiResponse<List<InternalUserResponse>> getUsersBatch(BatchUsersRequest request) {
        log.warn("Feign fallback triggered for getUsersBatch. Request userIds count={}", 
                request != null && request.userIds() != null ? request.userIds().size() : 0);
        return ApiResponse.success(List.of());
    }

    @Override
    public ApiResponse<InternalUserResponse> getUserByEmail(String email) {
        log.warn("Feign fallback triggered for getUserByEmail. email={}", email);
        return ApiResponse.error(404, "User not found (fallback)");
    }
}
