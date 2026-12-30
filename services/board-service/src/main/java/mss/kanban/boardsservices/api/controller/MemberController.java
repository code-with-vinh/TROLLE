package mss.kanban.boardsservices.api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mss.kanban.boardsservices.api.dto.BoardMapper;
import mss.kanban.boardsservices.api.dto.BoardMemberResponse;
import mss.kanban.boardsservices.api.dto.ChangeMemberRoleRequest;
import mss.kanban.boardsservices.application.usecase.MemberUseCase;
import mss.kanban.common.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/boards/{boardId}/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberUseCase memberUseCase;
    private final BoardMapper boardMapper;

    // B-10: Lấy danh sách thành viên
    @GetMapping
    public ResponseEntity<ApiResponse<List<BoardMemberResponse>>> getMembers(
            @RequestHeader("X-User-Id") String currentUserId,
            @PathVariable String boardId) {
        List<BoardMemberResponse> members = memberUseCase.getMembers(currentUserId, boardId).stream()
                .map(boardMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(members));
    }

    // B-14: Đổi role thành viên
    @PutMapping("/{userId}/role")
    public ResponseEntity<ApiResponse<BoardMemberResponse>> changeMemberRole(
            @RequestHeader("X-User-Id") String currentUserId,
            @PathVariable String boardId,
            @PathVariable String userId,
            @Valid @RequestBody ChangeMemberRoleRequest request) {
        return ResponseEntity.ok(ApiResponse.success(boardMapper.toResponse(
                memberUseCase.changeMemberRole(currentUserId, boardId, userId, boardMapper.toCommand(request)))));
    }

    // B-15: Xoá thành viên khỏi board
    @DeleteMapping("/{userId}")
    public ResponseEntity<ApiResponse<Void>> removeMember(
            @RequestHeader("X-User-Id") String currentUserId,
            @PathVariable String boardId,
            @PathVariable String userId) {
        memberUseCase.removeMember(currentUserId, boardId, userId);
        return ResponseEntity.ok(ApiResponse.success("Member removed successfully.", null));
    }

    // B-21: Rời khỏi board
    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse<Void>> leaveBoard(
            @RequestHeader("X-User-Id") String currentUserId,
            @PathVariable String boardId) {
        memberUseCase.leaveBoard(currentUserId, boardId);
        return ResponseEntity.ok(ApiResponse.success("You have left the board.", null));
    }
}
