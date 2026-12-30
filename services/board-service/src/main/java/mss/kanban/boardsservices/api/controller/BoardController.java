package mss.kanban.boardsservices.api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mss.kanban.boardsservices.api.dto.BoardMapper;
import mss.kanban.boardsservices.api.dto.BoardResponse;
import mss.kanban.boardsservices.api.dto.CreateBoardRequest;
import mss.kanban.boardsservices.api.dto.FavoriteRequest;
import mss.kanban.boardsservices.api.dto.JoinBoardRequest;
import mss.kanban.boardsservices.api.dto.MessageResponse;
import mss.kanban.boardsservices.api.dto.TransferOwnershipRequest;
import mss.kanban.boardsservices.api.dto.UpdateBoardRequest;
import mss.kanban.boardsservices.application.usecase.BoardUseCase;
import mss.kanban.common.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/boards")
@RequiredArgsConstructor
public class BoardController {

    private final BoardUseCase boardUseCase;
    private final BoardMapper boardMapper;

    // B-01: Tạo board mới
    @PostMapping
    public ResponseEntity<ApiResponse<BoardResponse>> createBoard(
            @RequestHeader("X-User-Id") String currentUserId,
            @Valid @RequestBody CreateBoardRequest request) {
        BoardResponse response = boardMapper.toResponse(
                boardUseCase.createBoard(currentUserId, boardMapper.toCommand(request)));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(response));
    }

    // B-02: Lấy danh sách board của tôi
    @GetMapping
    public ResponseEntity<ApiResponse<List<BoardResponse>>> getMyBoards(
            @RequestHeader("X-User-Id") String currentUserId) {
        List<BoardResponse> boards = boardUseCase.getMyBoards(currentUserId).stream()
                .map(boardMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(boards));
    }

    // B-03: Lấy chi tiết một board
    @GetMapping("/{boardId}")
    public ResponseEntity<ApiResponse<BoardResponse>> getBoard(
            @RequestHeader("X-User-Id") String currentUserId,
            @PathVariable String boardId) {
        return ResponseEntity.ok(ApiResponse.success(
                boardMapper.toResponse(boardUseCase.getBoard(currentUserId, boardId))));
    }

    // B-04: Cập nhật board
    @PutMapping("/{boardId}")
    public ResponseEntity<ApiResponse<BoardResponse>> updateBoard(
            @RequestHeader("X-User-Id") String currentUserId,
            @PathVariable String boardId,
            @Valid @RequestBody UpdateBoardRequest request) {
        return ResponseEntity.ok(ApiResponse.success(boardMapper.toResponse(
                boardUseCase.updateBoard(currentUserId, boardId, boardMapper.toCommand(request)))));
    }

    // B-05: Archive board
    @PutMapping("/{boardId}/archive")
    public ResponseEntity<ApiResponse<MessageResponse>> archiveBoard(
            @RequestHeader("X-User-Id") String currentUserId,
            @PathVariable String boardId) {
        return ResponseEntity.ok(ApiResponse.success(
                new MessageResponse(boardUseCase.archiveBoard(currentUserId, boardId))));
    }

    // B-06: Unarchive board
    @PutMapping("/{boardId}/unarchive")
    public ResponseEntity<ApiResponse<MessageResponse>> unarchiveBoard(
            @RequestHeader("X-User-Id") String currentUserId,
            @PathVariable String boardId) {
        return ResponseEntity.ok(ApiResponse.success(
                new MessageResponse(boardUseCase.unarchiveBoard(currentUserId, boardId))));
    }

    // B-07: Xóa board
    @DeleteMapping("/{boardId}")
    public ResponseEntity<ApiResponse<Void>> deleteBoard(
            @RequestHeader("X-User-Id") String currentUserId,
            @PathVariable String boardId) {
        boardUseCase.deleteBoard(currentUserId, boardId);
        return ResponseEntity.ok(ApiResponse.success("Board deleted successfully.", null));
    }

    // B-08: Join board bằng code
    @PostMapping("/join")
    public ResponseEntity<ApiResponse<BoardResponse>> joinByCode(
            @RequestHeader("X-User-Id") String currentUserId,
            @Valid @RequestBody JoinBoardRequest request) {
        return ResponseEntity.ok(ApiResponse.success(boardMapper.toResponse(
                boardUseCase.joinByCode(currentUserId, boardMapper.toCommand(request)))));
    }

    // B-09: Regenerate board code
    @PostMapping("/{boardId}/regenerate-code")
    public ResponseEntity<ApiResponse<BoardResponse>> regenerateCode(
            @RequestHeader("X-User-Id") String currentUserId,
            @PathVariable String boardId) {
        return ResponseEntity.ok(ApiResponse.success(
                boardMapper.toResponse(boardUseCase.regenerateCode(currentUserId, boardId))));
    }

    // B-23: Đánh dấu / bỏ đánh dấu sao (favorite) board cho user hiện tại
    @PutMapping("/{boardId}/favorite")
    public ResponseEntity<ApiResponse<BoardResponse>> setFavorite(
            @RequestHeader("X-User-Id") String currentUserId,
            @PathVariable String boardId,
            @RequestBody FavoriteRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                boardMapper.toResponse(boardUseCase.setFavorite(currentUserId, boardId, request.favorite()))));
    }

    // B-22: Chuyển quyền sở hữu board
    @PutMapping("/{boardId}/owner")
    public ResponseEntity<ApiResponse<MessageResponse>> transferOwnership(
            @RequestHeader("X-User-Id") String currentUserId,
            @PathVariable String boardId,
            @Valid @RequestBody TransferOwnershipRequest request) {
        return ResponseEntity.ok(ApiResponse.success(new MessageResponse(
                boardUseCase.transferOwnership(currentUserId, boardId, boardMapper.toCommand(request)))));
    }
}
