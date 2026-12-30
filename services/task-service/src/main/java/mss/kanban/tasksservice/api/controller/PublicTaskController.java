package mss.kanban.tasksservice.api.controller;

import lombok.RequiredArgsConstructor;
import mss.kanban.common.dto.ApiResponse;
import mss.kanban.tasksservice.application.port.in.TaskCrudUseCase;
import mss.kanban.tasksservice.dto.response.TaskResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Unauthenticated read-only access to tasks of a PUBLIC-visibility board.
 * Routed without the gateway JWT filter; 404 if the board is not public.
 */
@RestController
@RequestMapping("/api/v1/public/tasks")
@RequiredArgsConstructor
public class PublicTaskController {

    private final TaskCrudUseCase taskCrudUseCase;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getPublicTasks(@RequestParam String boardId) {
        return ResponseEntity.ok(ApiResponse.success(taskCrudUseCase.getPublicTasks(boardId)));
    }
}
