package mss.kanban.boardsservices.application.usecase;

import lombok.RequiredArgsConstructor;
import mss.kanban.boardsservices.application.command.InviteMemberCommand;
import mss.kanban.boardsservices.application.dto.BoardInvitationResult;
import mss.kanban.boardsservices.application.port.out.BoardEventPublisherPort;
import mss.kanban.boardsservices.application.port.out.InvitationTokenPort;
import mss.kanban.boardsservices.domain.aggregate.Board;
import mss.kanban.boardsservices.domain.entity.BoardInvitation;
import mss.kanban.boardsservices.domain.entity.BoardMember;
import mss.kanban.boardsservices.domain.repository.BoardInvitationRepository;
import mss.kanban.boardsservices.domain.repository.BoardMemberRepository;
import mss.kanban.boardsservices.domain.repository.BoardRepository;
import mss.kanban.boardsservices.domain.service.BoardAuthorizationService;
import mss.kanban.boardsservices.domain.vo.InvitationStatus;
import mss.kanban.boardsservices.domain.vo.JoinMethod;
import mss.kanban.common.exception.ResourceNotFoundException;
import mss.kanban.event.board.BoardInvitationCreatedEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvitationUseCaseService implements InvitationUseCase {

    private static final long INVITATION_EXPIRY_DAYS = 7;

    private final BoardMemberRepository boardMemberRepository;
    private final BoardInvitationRepository boardInvitationRepository;
    private final InvitationTokenPort invitationTokenService;
    private final BoardAuthorizationService authorizationService;
    private final BoardRepository boardRepository;
    private final BoardEventPublisherPort boardEventPublisher;

    @Override
    @Transactional
    public BoardInvitationResult inviteMember(String currentUserId, String boardId, InviteMemberCommand command) {
        Board board = authorizationService.requireBoard(boardId);
        authorizationService.requireOwner(board, currentUserId);

        String email = command.email().trim().toLowerCase();

        if (boardInvitationRepository.existsByBoardIdAndEmailIgnoreCaseAndStatus(
                boardId, email, InvitationStatus.PENDING.name())) {
            throw new IllegalArgumentException("An invitation is already pending for this email.");
        }

        String rawToken = invitationTokenService.generateRawToken();
        String tokenHash = invitationTokenService.hashToken(rawToken);

        BoardInvitation invitation = BoardInvitation.create(
                boardId,
                email,
                command.role(),
                tokenHash,
                currentUserId,
                OffsetDateTime.now().plusDays(INVITATION_EXPIRY_DAYS)
        );

        BoardInvitation saved = boardInvitationRepository.save(invitation);

        // Publish invitation created event to notify user via email/in-app notifications
        boardEventPublisher.publishBoardInvitationCreated(new BoardInvitationCreatedEvent(
                saved.getId(),
                boardId,
                board.getTitle(),
                email,
                command.role(),
                rawToken,
                currentUserId,
                saved.getExpiresAt(),
                OffsetDateTime.now()
        ));

        return BoardInvitationResult.from(saved, rawToken);
    }

    @Override
    @Transactional
    public BoardInvitationResult acceptInvitation(String rawToken, String currentUserId) {
        if (!StringUtils.hasText(currentUserId)) {
            throw new IllegalArgumentException("You must be logged in to accept an invitation.");
        }

        String tokenHash = invitationTokenService.hashToken(rawToken);
        BoardInvitation invitation = boardInvitationRepository
                .findByTokenHashAndStatus(tokenHash, InvitationStatus.PENDING.name())
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired invitation token."));

        if (invitation.isExpired()) {
            invitation.markExpired();
            boardInvitationRepository.save(invitation);
            throw new IllegalArgumentException("Invitation has expired.");
        }

        // Add user as a board member if not already a member.
        if (!boardMemberRepository.existsByBoardIdAndUserId(invitation.getBoardId(), currentUserId)) {
            BoardMember newMember = BoardMember.createWithRole(
                    invitation.getBoardId(),
                    currentUserId,
                    invitation.getInvitedRole(),
                    JoinMethod.INVITED,
                    invitation.getInvitedBy()
            );
            boardMemberRepository.save(newMember);
        }

        invitation.accept();
        BoardInvitation saved = boardInvitationRepository.save(invitation);

        return BoardInvitationResult.from(saved, rawToken);
    }

    @Override
    @Transactional
    public String declineInvitation(String rawToken) {
        String tokenHash = invitationTokenService.hashToken(rawToken);
        BoardInvitation invitation = boardInvitationRepository
                .findByTokenHashAndStatus(tokenHash, InvitationStatus.PENDING.name())
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired invitation token."));

        invitation.decline();
        boardInvitationRepository.save(invitation);

        return "Invitation declined.";
    }

    @Override
    @Transactional(readOnly = true)
    public List<BoardInvitationResult> getPendingInvitations(String currentUserId, String boardId) {
        Board board = authorizationService.requireBoard(boardId);
        authorizationService.requireOwner(board, currentUserId);
        return boardInvitationRepository
                .findAllByBoardIdAndStatus(boardId, InvitationStatus.PENDING.name())
                .stream()
                .map(BoardInvitationResult::from)
                .toList();
    }

    @Override
    @Transactional
    public void cancelInvitation(String currentUserId, String boardId, String invitationId) {
        Board board = authorizationService.requireBoard(boardId);
        authorizationService.requireOwner(board, currentUserId);

        BoardInvitation invitation = boardInvitationRepository.findById(invitationId)
                .orElseThrow(() -> new ResourceNotFoundException("BoardInvitation", invitationId));

        if (!invitation.getBoardId().equals(boardId)) {
            throw new IllegalArgumentException("Invitation does not belong to this board.");
        }
        if (!invitation.isPending()) {
            throw new IllegalArgumentException("Only pending invitations can be cancelled.");
        }

        boardInvitationRepository.delete(invitation);
    }

    @Override
    @Transactional(readOnly = true)
    public BoardInvitationResult getInvitation(String rawToken) {
        if (!org.springframework.util.StringUtils.hasText(rawToken)) {
            throw new IllegalArgumentException("Token cannot be blank.");
        }
        String tokenHash = invitationTokenService.hashToken(rawToken);
        mss.kanban.boardsservices.domain.entity.BoardInvitation invitation = boardInvitationRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new ResourceNotFoundException("BoardInvitation", "token"));
        return BoardInvitationResult.from(invitation, rawToken);
    }
}

