package mss.kanban.boardsservices.api.controller;

import lombok.RequiredArgsConstructor;
import mss.kanban.boardsservices.api.dto.BoardMapper;
import mss.kanban.boardsservices.api.dto.BoardPermissionResponse;
import mss.kanban.boardsservices.application.usecase.InternalBoardUseCase;
import mss.kanban.common.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/boards")
@RequiredArgsConstructor
public class InternalBoardController {

    private final InternalBoardUseCase internalBoardUseCase;
    private final BoardMapper boardMapper;

    @GetMapping("/{boardId}/permissions")
    public ResponseEntity<ApiResponse<BoardPermissionResponse>> checkPermission(
            @PathVariable String boardId,
            @RequestParam String userId) {
        return ResponseEntity.ok(ApiResponse.success(
                boardMapper.toResponse(internalBoardUseCase.checkPermission(boardId, userId))));
    }

    @GetMapping("/{boardId}/public")
    public ResponseEntity<ApiResponse<Boolean>> isPublic(@PathVariable String boardId) {
        return ResponseEntity.ok(ApiResponse.success(internalBoardUseCase.isPublicBoard(boardId)));
    }

    @GetMapping("/{boardId}/columns/{columnId}/done")
    public ResponseEntity<ApiResponse<Boolean>> isDoneColumn(
            @PathVariable String boardId,
            @PathVariable String columnId) {
        return ResponseEntity.ok(ApiResponse.success(internalBoardUseCase.isDoneColumn(boardId, columnId)));
    }
}
