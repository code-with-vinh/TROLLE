package mss.kanban.boardsservices.api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mss.kanban.boardsservices.api.dto.BoardInvitationResponse;
import mss.kanban.boardsservices.api.dto.BoardMapper;
import mss.kanban.boardsservices.api.dto.InviteMemberRequest;
import mss.kanban.boardsservices.api.dto.MessageResponse;
import mss.kanban.boardsservices.application.usecase.InvitationUseCase;
import mss.kanban.common.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/boards")
@RequiredArgsConstructor
public class InvitationController {

    private final InvitationUseCase invitationUseCase;
    private final BoardMapper boardMapper;

    // B-11: Gửi lời mời tham gia board
    @PostMapping("/{boardId}/invitations")
    public ResponseEntity<ApiResponse<BoardInvitationResponse>> inviteMember(
            @RequestHeader("X-User-Id") String currentUserId,
            @PathVariable String boardId,
            @Valid @RequestBody InviteMemberRequest request) {
        BoardInvitationResponse response = boardMapper.toResponse(
                invitationUseCase.inviteMember(currentUserId, boardId, boardMapper.toCommand(request)));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(response));
    }

    // B-12: Chấp nhận lời mời (yêu cầu user đăng nhập để link invitation với userId)
    @PostMapping("/invitations/accept")
    public ResponseEntity<ApiResponse<BoardInvitationResponse>> acceptInvitation(
            @RequestHeader("X-User-Id") String currentUserId,
            @RequestParam String token) {
        return ResponseEntity.ok(ApiResponse.success(
                boardMapper.toResponse(invitationUseCase.acceptInvitation(token, currentUserId))));
    }

    // B-13: Từ chối lời mời
    @PostMapping("/invitations/decline")
    public ResponseEntity<ApiResponse<MessageResponse>> declineInvitation(@RequestParam String token) {
        return ResponseEntity.ok(ApiResponse.success(
                new MessageResponse(invitationUseCase.declineInvitation(token))));
    }

    // B-23: Lấy danh sách lời mời pending
    @GetMapping("/{boardId}/invitations")
    public ResponseEntity<ApiResponse<List<BoardInvitationResponse>>> getPendingInvitations(
            @RequestHeader("X-User-Id") String currentUserId,
            @PathVariable String boardId) {
        List<BoardInvitationResponse> list = invitationUseCase
                .getPendingInvitations(currentUserId, boardId).stream()
                .map(boardMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    // B-24: Hủy lời mời
    @DeleteMapping("/{boardId}/invitations/{invitationId}")
    public ResponseEntity<ApiResponse<Void>> cancelInvitation(
            @RequestHeader("X-User-Id") String currentUserId,
            @PathVariable String boardId,
            @PathVariable String invitationId) {
        invitationUseCase.cancelInvitation(currentUserId, boardId, invitationId);
        return ResponseEntity.ok(ApiResponse.success("Invitation cancelled.", null));
    }

    // Lấy thông tin lời mời bằng token
    @GetMapping("/invitations/status")
    public ResponseEntity<ApiResponse<BoardInvitationResponse>> getInvitationStatus(@RequestParam String token) {
        return ResponseEntity.ok(ApiResponse.success(
                boardMapper.toResponse(invitationUseCase.getInvitation(token))));
    }
}

