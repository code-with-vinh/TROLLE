package mss.kanban.boardsservices.api.controller;

import lombok.RequiredArgsConstructor;
import mss.kanban.boardsservices.api.dto.BoardMapper;
import mss.kanban.boardsservices.api.dto.PublicBoardResponse;
import mss.kanban.boardsservices.application.usecase.InternalBoardUseCase;
import mss.kanban.common.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Unauthenticated read-only access to PUBLIC-visibility boards.
 * Routed without the gateway JWT filter; returns 404 for non-public boards.
 */
@RestController
@RequestMapping("/api/v1/public/boards")
@RequiredArgsConstructor
public class PublicBoardController {

    private final InternalBoardUseCase internalBoardUseCase;
    private final BoardMapper boardMapper;

    @GetMapping("/{boardId}")
    public ResponseEntity<ApiResponse<PublicBoardResponse>> getPublicBoard(@PathVariable String boardId) {
        return ResponseEntity.ok(ApiResponse.success(
                boardMapper.toPublicResponse(internalBoardUseCase.getPublicBoard(boardId))));
    }
}
