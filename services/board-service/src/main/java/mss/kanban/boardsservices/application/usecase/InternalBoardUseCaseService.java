package mss.kanban.boardsservices.application.usecase;

import lombok.RequiredArgsConstructor;
import mss.kanban.boardsservices.application.dto.BoardPermissionResult;
import mss.kanban.boardsservices.application.dto.BoardResult;
import mss.kanban.boardsservices.application.dto.ColumnResult;
import mss.kanban.boardsservices.application.dto.PublicBoardResult;
import mss.kanban.boardsservices.domain.aggregate.Board;
import mss.kanban.boardsservices.domain.repository.BoardMemberRepository;
import mss.kanban.boardsservices.domain.repository.BoardRepository;
import mss.kanban.boardsservices.domain.repository.KanbanColumnRepository;
import mss.kanban.boardsservices.domain.service.BoardAuthorizationService;
import mss.kanban.boardsservices.domain.vo.Visibility;
import mss.kanban.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InternalBoardUseCaseService implements InternalBoardUseCase {

    private final BoardMemberRepository boardMemberRepository;
    private final BoardRepository boardRepository;
    private final KanbanColumnRepository kanbanColumnRepository;
    private final BoardAuthorizationService authorizationService;

    @Override
    @Transactional(readOnly = true)
    public BoardPermissionResult checkPermission(String boardId, String userId) {
        authorizationService.requireBoardExists(boardId);

        return boardMemberRepository.findByBoardIdAndUserId(boardId, userId)
                .map(member -> new BoardPermissionResult(boardId, userId, member.getRole(), true))
                .orElseGet(() -> new BoardPermissionResult(boardId, userId, null, false));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isPublicBoard(String boardId) {
        return boardRepository.findById(boardId)
                .map(board -> Visibility.PUBLIC.name().equals(board.getVisibility()))
                .orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isDoneColumn(String boardId, String columnId) {
        return kanbanColumnRepository.findByIdAndBoardId(columnId, boardId)
                .map(column -> column.isDoneColumn())
                .orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public PublicBoardResult getPublicBoard(String boardId) {
        Board board = boardRepository.findById(boardId)
                .filter(b -> Visibility.PUBLIC.name().equals(b.getVisibility()))
                .orElseThrow(() -> new ResourceNotFoundException("PublicBoard", boardId));
        List<ColumnResult> columns = kanbanColumnRepository.findAllByBoardIdOrderByPosition(boardId).stream()
                .map(ColumnResult::from)
                .toList();
        return new PublicBoardResult(BoardResult.from(board), columns);
    }
}
