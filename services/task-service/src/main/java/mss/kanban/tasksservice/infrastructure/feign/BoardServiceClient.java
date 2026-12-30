package mss.kanban.tasksservice.infrastructure.feign;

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

    @GetMapping("/internal/boards/{boardId}/public")
    ApiResponse<Boolean> isPublicBoard(
            @PathVariable("boardId") String boardId
    );

    @GetMapping("/internal/boards/{boardId}/columns/{columnId}/done")
    ApiResponse<Boolean> isDoneColumn(
            @PathVariable("boardId") String boardId,
            @PathVariable("columnId") String columnId
    );
}
