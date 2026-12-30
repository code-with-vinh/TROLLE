package mss.kanban.boardsservices.application.usecase;

import lombok.RequiredArgsConstructor;
import mss.kanban.boardsservices.application.command.ChangeMemberRoleCommand;
import mss.kanban.boardsservices.application.dto.BoardMemberResult;
import mss.kanban.boardsservices.domain.aggregate.Board;
import mss.kanban.boardsservices.domain.entity.BoardMember;
import mss.kanban.boardsservices.domain.repository.BoardMemberRepository;
import mss.kanban.boardsservices.domain.service.BoardAuthorizationService;
import mss.kanban.boardsservices.domain.vo.MemberRole;
import mss.kanban.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class MemberUseCaseService implements MemberUseCase {

    private static final Set<MemberRole> ASSIGNABLE_ROLES = Set.of(MemberRole.ADMIN, MemberRole.MEMBER);

    private final BoardMemberRepository boardMemberRepository;
    private final BoardAuthorizationService authorizationService;

    @Override
    @Transactional(readOnly = true)
    public List<BoardMemberResult> getMembers(String currentUserId, String boardId) {
        authorizationService.requireBoardExists(boardId);
        authorizationService.requireMember(boardId, currentUserId);
        return boardMemberRepository.findAllByBoardId(boardId).stream()
                .map(BoardMemberResult::from)
                .toList();
    }

    @Override
    @Transactional
    public BoardMemberResult changeMemberRole(String currentUserId, String boardId,
                                                String targetUserId, ChangeMemberRoleCommand command) {
        authorizationService.requireBoardExists(boardId);
        authorizationService.requireAdmin(boardId, currentUserId);

        MemberRole newRole = MemberRole.fromString(command.role());
        if (!ASSIGNABLE_ROLES.contains(newRole)) {
            throw new IllegalArgumentException("Invalid role. Allowed: ADMIN, MEMBER.");
        }

        BoardMember target = boardMemberRepository.findByBoardIdAndUserId(boardId, targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("BoardMember", targetUserId));

        target.changeRole(newRole);
        return BoardMemberResult.from(boardMemberRepository.save(target));
    }

    @Override
    @Transactional
    public void removeMember(String currentUserId, String boardId, String targetUserId) {
        authorizationService.requireBoardExists(boardId);
        authorizationService.requireAdmin(boardId, currentUserId);

        BoardMember target = boardMemberRepository.findByBoardIdAndUserId(boardId, targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("BoardMember", targetUserId));

        if (target.isOwner()) {
            throw new IllegalArgumentException("Cannot remove the board owner.");
        }

        boardMemberRepository.delete(target);
    }

    @Override
    @Transactional
    public void leaveBoard(String currentUserId, String boardId) {
        Board board = authorizationService.requireBoard(boardId);

        if (board.getOwnerId().equals(currentUserId)) {
            throw new IllegalArgumentException("Owner cannot leave the board. Transfer ownership first.");
        }

        BoardMember member = boardMemberRepository.findByBoardIdAndUserId(boardId, currentUserId)
                .orElseThrow(() -> new IllegalArgumentException("You are not a member of this board."));

        boardMemberRepository.delete(member);
    }
}
