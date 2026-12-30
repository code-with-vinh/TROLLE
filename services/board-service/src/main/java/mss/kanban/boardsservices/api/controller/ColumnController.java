package mss.kanban.boardsservices.api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mss.kanban.boardsservices.api.dto.BoardMapper;
import mss.kanban.boardsservices.api.dto.ColumnResponse;
import mss.kanban.boardsservices.api.dto.CreateColumnRequest;
import mss.kanban.boardsservices.api.dto.MoveColumnRequest;
import mss.kanban.boardsservices.api.dto.UpdateColumnRequest;
import mss.kanban.boardsservices.application.usecase.ColumnUseCase;
import mss.kanban.common.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/boards/{boardId}/columns")
@RequiredArgsConstructor
public class ColumnController {

    private final ColumnUseCase columnUseCase;
    private final BoardMapper boardMapper;

    // B-16: Tạo cột mới
    @PostMapping
    public ResponseEntity<ApiResponse<ColumnResponse>> createColumn(
            @RequestHeader("X-User-Id") String currentUserId,
            @PathVariable String boardId,
            @Valid @RequestBody CreateColumnRequest request) {
        ColumnResponse response = boardMapper.toResponse(
                columnUseCase.createColumn(currentUserId, boardId, boardMapper.toCommand(request)));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(response));
    }

    // B-17: Cập nhật cột
    @PutMapping("/{columnId}")
    public ResponseEntity<ApiResponse<ColumnResponse>> updateColumn(
            @RequestHeader("X-User-Id") String currentUserId,
            @PathVariable String boardId,
            @PathVariable String columnId,
            @Valid @RequestBody UpdateColumnRequest request) {
        return ResponseEntity.ok(ApiResponse.success(boardMapper.toResponse(
                columnUseCase.updateColumn(currentUserId, boardId, columnId, boardMapper.toCommand(request)))));
    }

    // B-18: Reorder cột (drag & drop)
    @PutMapping("/{columnId}/position")
    public ResponseEntity<ApiResponse<ColumnResponse>> moveColumn(
            @RequestHeader("X-User-Id") String currentUserId,
            @PathVariable String boardId,
            @PathVariable String columnId,
            @Valid @RequestBody MoveColumnRequest request) {
        return ResponseEntity.ok(ApiResponse.success(boardMapper.toResponse(
                columnUseCase.moveColumn(currentUserId, boardId, columnId, boardMapper.toCommand(request)))));
    }

    // B-19: Xóa cột
    @DeleteMapping("/{columnId}")
    public ResponseEntity<ApiResponse<Void>> deleteColumn(
            @RequestHeader("X-User-Id") String currentUserId,
            @PathVariable String boardId,
            @PathVariable String columnId) {
        columnUseCase.deleteColumn(currentUserId, boardId, columnId);
        return ResponseEntity.ok(ApiResponse.success("Column deleted successfully.", null));
    }

    // B-20: Lấy danh sách cột của board
    @GetMapping
    public ResponseEntity<ApiResponse<List<ColumnResponse>>> getColumns(
            @RequestHeader("X-User-Id") String currentUserId,
            @PathVariable String boardId) {
        List<ColumnResponse> columns = columnUseCase.getColumns(currentUserId, boardId).stream()
                .map(boardMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(columns));
    }
}
