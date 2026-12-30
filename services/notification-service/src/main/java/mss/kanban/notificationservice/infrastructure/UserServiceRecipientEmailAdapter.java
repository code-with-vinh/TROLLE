package mss.kanban.notificationservice.infrastructure;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mss.kanban.common.dto.ApiResponse;
import mss.kanban.notificationservice.application.port.RecipientEmailPort;
import mss.kanban.notificationservice.infrastructure.feign.BatchUsersRequest;
import mss.kanban.notificationservice.infrastructure.feign.InternalUserResponse;
import mss.kanban.notificationservice.infrastructure.feign.UserServiceClient;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserServiceRecipientEmailAdapter implements RecipientEmailPort {

    private final UserServiceClient userServiceClient;

    @Override
    public Optional<String> resolveEmail(String userId) {
        if (!StringUtils.hasText(userId)) {
            return Optional.empty();
        }

        try {
            ApiResponse<List<InternalUserResponse>> response = userServiceClient.getUsersBatch(
                    new BatchUsersRequest(List.of(userId.trim()))
            );

            if (response == null || response.getData() == null) {
                return Optional.empty();
            }

            return response.getData().stream()
                    .findFirst()
                    .map(InternalUserResponse::email)
                    .filter(StringUtils::hasText);
        } catch (Exception ex) {
            log.warn("Failed to resolve recipient email from user-service via Feign. userId={}, error={}",
                    userId, ex.getMessage());
            return Optional.empty();
        }
    }
}
