package mss.kanban.realtime.infrastructure.feign;

import mss.kanban.common.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
    name = "board-service",
    fallback = BoardServiceClientFallback.class
)
public interface BoardServiceClient {

    @GetMapping("/internal/boards/{boardId}/permissions")
    ApiResponse<BoardPermissionResponse> checkPermission(
            @PathVariable("boardId") String boardId,
            @RequestParam("userId") String userId
    );
}
