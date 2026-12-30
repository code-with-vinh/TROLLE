package mss.kanban.boardsservices.domain.service;

import lombok.RequiredArgsConstructor;
import mss.kanban.boardsservices.domain.aggregate.Board;
import mss.kanban.boardsservices.domain.entity.BoardMember;
import mss.kanban.boardsservices.domain.repository.BoardMemberRepository;
import mss.kanban.boardsservices.domain.repository.BoardRepository;
import mss.kanban.common.exception.AccessDeniedException;
import mss.kanban.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Domain service for authorization checks across board-related operations.
 * Centralizes access control logic that was previously duplicated across use cases.
 */
@Service
@RequiredArgsConstructor
public class BoardAuthorizationService {

    private final BoardRepository boardRepository;
    private final BoardMemberRepository boardMemberRepository;

    public void requireBoardExists(String boardId) {
        if (!boardRepository.existsById(boardId)) {
            throw new ResourceNotFoundException("Board", boardId);
        }
    }

    public Board requireBoard(String boardId) {
        return boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board", boardId));
    }

    public void requireMember(String boardId, String userId) {
        if (!boardMemberRepository.existsByBoardIdAndUserId(boardId, userId)) {
            throw new AccessDeniedException("You are not a member of this board.");
        }
    }

    public BoardMember requireMembership(String boardId, String userId) {
        return boardMemberRepository.findByBoardIdAndUserId(boardId, userId)
                .orElseThrow(() -> new AccessDeniedException("You are not a member of this board."));
    }

    public BoardMember requireAdmin(String boardId, String userId) {
        BoardMember member = requireMembership(boardId, userId);
        if (!member.isAdmin()) {
            throw new AccessDeniedException("You do not have permission to perform this action.");
        }
        return member;
    }

    public void requireOwner(Board board, String userId) {
        if (!board.getOwnerId().equals(userId)) {
            throw new AccessDeniedException("Only the board owner can perform this action.");
        }
    }
}
