package mss.kanban.notificationservice.infrastructure.feign;

import mss.kanban.common.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(
    name = "user-service",
    fallback = UserServiceClientFallback.class
)
public interface UserServiceClient {

    @PostMapping("/internal/users/batch")
    ApiResponse<List<InternalUserResponse>> getUsersBatch(@RequestBody BatchUsersRequest request);

    @org.springframework.web.bind.annotation.GetMapping("/internal/users/by-email")
    ApiResponse<InternalUserResponse> getUserByEmail(@org.springframework.web.bind.annotation.RequestParam("email") String email);
}
