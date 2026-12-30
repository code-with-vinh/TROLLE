package mss.kanban.boardsservices.application.usecase;

import lombok.RequiredArgsConstructor;
import mss.kanban.boardsservices.application.command.CreateBoardCommand;
import mss.kanban.boardsservices.application.command.JoinBoardCommand;
import mss.kanban.boardsservices.application.command.TransferOwnershipCommand;
import mss.kanban.boardsservices.application.command.UpdateBoardCommand;
import mss.kanban.boardsservices.application.dto.BoardResult;
import mss.kanban.boardsservices.application.port.out.BoardCodeGeneratorPort;
import mss.kanban.boardsservices.application.port.out.LexoRankPort;
import mss.kanban.boardsservices.domain.aggregate.Board;
import mss.kanban.boardsservices.domain.entity.BoardMember;
import mss.kanban.boardsservices.domain.entity.KanbanColumn;
import mss.kanban.boardsservices.domain.repository.BoardMemberRepository;
import mss.kanban.boardsservices.domain.repository.BoardRepository;
import mss.kanban.boardsservices.domain.repository.KanbanColumnRepository;
import mss.kanban.boardsservices.domain.service.BoardAuthorizationService;
import mss.kanban.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BoardUseCaseService implements BoardUseCase {

    private final BoardRepository boardRepository;
    private final BoardMemberRepository boardMemberRepository;
    private final KanbanColumnRepository kanbanColumnRepository;
    private final BoardCodeGeneratorPort boardCodeGenerator;
    private final LexoRankPort lexoRankService;
    private final BoardAuthorizationService authorizationService;

    @Override
    @Transactional
    public BoardResult createBoard(String currentUserId, CreateBoardCommand command) {
        Board board = Board.create(
                command.title(),
                command.description(),
                command.visibility(),
                currentUserId,
                command.backgroundType(),
                command.backgroundValue(),
                generateUniqueCode()
        );
        Board saved = boardRepository.save(board);

        BoardMember owner = BoardMember.createOwner(saved.getId(), currentUserId);
        boardMemberRepository.save(owner);

        seedColumns(saved.getId(), command.seedColumns());

        return BoardResult.from(saved);
    }

    /** Creates the template's starter columns (if any) in order, marking a "Done" column as the done column. */
    private void seedColumns(String boardId, List<String> columnTitles) {
        if (columnTitles == null || columnTitles.isEmpty()) {
            return;
        }
        String position = null;
        for (String rawTitle : columnTitles) {
            if (!StringUtils.hasText(rawTitle)) {
                continue;
            }
            String title = rawTitle.trim();
            position = (position == null) ? lexoRankService.initial() : lexoRankService.after(position);
            KanbanColumn column = KanbanColumn.create(
                    boardId,
                    title,
                    position,
                    null,
                    null,
                    "done".equalsIgnoreCase(title)
            );
            kanbanColumnRepository.save(column);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<BoardResult> getMyBoards(String currentUserId) {
        return boardRepository.findAllByMemberUserId(currentUserId).stream()
                .map(board -> BoardResult.from(board, isFavorite(currentUserId, board.getId())))
                .toList();
    }

    private boolean isFavorite(String userId, String boardId) {
        return boardMemberRepository.findByBoardIdAndUserId(boardId, userId)
                .map(BoardMember::isFavorite)
                .orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public BoardResult getBoard(String currentUserId, String boardId) {
        Board board = authorizationService.requireBoard(boardId);
        authorizationService.requireMember(boardId, currentUserId);
        return BoardResult.from(board, isFavorite(currentUserId, boardId));
    }

    @Override
    @Transactional
    public BoardResult updateBoard(String currentUserId, String boardId, UpdateBoardCommand command) {
        Board board = authorizationService.requireBoard(boardId);
        authorizationService.requireAdmin(boardId, currentUserId);

        board.updateDetails(
                command.title(),
                command.description(),
                command.visibility(),
                command.backgroundType(),
                command.backgroundValue()
        );
        return BoardResult.from(boardRepository.save(board), isFavorite(currentUserId, boardId));
    }

    @Override
    @Transactional
    public String archiveBoard(String currentUserId, String boardId) {
        Board board = authorizationService.requireBoard(boardId);
        authorizationService.requireAdmin(boardId, currentUserId);

        board.archive(currentUserId);
        boardRepository.save(board);
        return "Board archived successfully.";
    }

    @Override
    @Transactional
    public String unarchiveBoard(String currentUserId, String boardId) {
        Board board = authorizationService.requireBoard(boardId);
        authorizationService.requireAdmin(boardId, currentUserId);

        board.unarchive();
        boardRepository.save(board);
        return "Board unarchived successfully.";
    }

    @Override
    @Transactional
    public void deleteBoard(String currentUserId, String boardId) {
        Board board = authorizationService.requireBoard(boardId);
        authorizationService.requireOwner(board, currentUserId);
        boardRepository.delete(board);
    }

    @Override
    @Transactional
    public BoardResult joinByCode(String currentUserId, JoinBoardCommand command) {
        Board board = boardRepository.findByBoardCode(command.boardCode().trim().toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Invalid board code."));

        if (!board.allowsJoinByCode()) {
            throw new IllegalArgumentException("This board does not accept join by code.");
        }
        if (boardMemberRepository.existsByBoardIdAndUserId(board.getId(), currentUserId)) {
            throw new IllegalArgumentException("You are already a member of this board.");
        }

        BoardMember member = BoardMember.createMember(
                board.getId(),
                currentUserId,
                mss.kanban.boardsservices.domain.vo.JoinMethod.CODE
        );
        boardMemberRepository.save(member);

        return BoardResult.from(board);
    }

    @Override
    @Transactional
    public BoardResult regenerateCode(String currentUserId, String boardId) {
        Board board = authorizationService.requireBoard(boardId);
        authorizationService.requireOwner(board, currentUserId);

        board.regenerateCode(generateUniqueCode());
        return BoardResult.from(boardRepository.save(board), isFavorite(currentUserId, boardId));
    }

    @Override
    @Transactional
    public String transferOwnership(String currentUserId, String boardId, TransferOwnershipCommand command) {
        Board board = authorizationService.requireBoard(boardId);
        authorizationService.requireOwner(board, currentUserId);

        BoardMember newOwnerMember = boardMemberRepository.findByBoardIdAndUserId(boardId, command.newOwnerId())
                .orElseThrow(() -> new IllegalArgumentException("Target user is not a member of this board."));

        BoardMember currentOwnerMember = boardMemberRepository.findByBoardIdAndUserId(boardId, currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("BoardMember", currentUserId));

        board.transferOwnership(command.newOwnerId());
        boardRepository.save(board);

        newOwnerMember.promoteToOwner();
        boardMemberRepository.save(newOwnerMember);

        currentOwnerMember.demoteToAdmin();
        boardMemberRepository.save(currentOwnerMember);

        return "Ownership transferred successfully.";
    }

    @Override
    @Transactional
    public BoardResult setFavorite(String currentUserId, String boardId, boolean favorite) {
        Board board = authorizationService.requireBoard(boardId);
        BoardMember member = boardMemberRepository.findByBoardIdAndUserId(boardId, currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("BoardMember", currentUserId));
        member.setFavorite(favorite);
        boardMemberRepository.save(member);
        return BoardResult.from(board, favorite);
    }

    // ── helpers ──

    private String generateUniqueCode() {
        for (int i = 0; i < 10; i++) {
            String code = boardCodeGenerator.generate();
            if (!boardRepository.existsByBoardCode(code)) {
                return code;
            }
        }
        throw new IllegalStateException("Failed to generate unique board code.");
    }
}
