package mss.kanban.boardsservices.application.usecase;

import lombok.RequiredArgsConstructor;
import mss.kanban.boardsservices.application.command.CreateColumnCommand;
import mss.kanban.boardsservices.application.command.MoveColumnCommand;
import mss.kanban.boardsservices.application.command.UpdateColumnCommand;
import mss.kanban.boardsservices.application.dto.ColumnResult;
import mss.kanban.boardsservices.application.port.out.LexoRankPort;
import mss.kanban.boardsservices.domain.entity.KanbanColumn;
import mss.kanban.boardsservices.domain.repository.KanbanColumnRepository;
import mss.kanban.boardsservices.domain.service.BoardAuthorizationService;
import mss.kanban.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ColumnUseCaseService implements ColumnUseCase {

    private final KanbanColumnRepository kanbanColumnRepository;
    private final LexoRankPort lexoRankService;
    private final BoardAuthorizationService authorizationService;
    private final mss.kanban.boardsservices.application.port.out.BoardEventPublisherPort boardEventPublisher;

    @Override
    @Transactional
    public ColumnResult createColumn(String currentUserId, String boardId, CreateColumnCommand command) {
        authorizationService.requireBoardExists(boardId);
        authorizationService.requireMember(boardId, currentUserId);

        List<KanbanColumn> existing = kanbanColumnRepository.findAllByBoardIdOrderByPosition(boardId);
        String position = existing.isEmpty()
                ? lexoRankService.initial()
                : lexoRankService.after(existing.getLast().getPosition());

        KanbanColumn column = KanbanColumn.create(
                boardId,
                command.title(),
                position,
                command.color(),
                command.wipLimit(),
                command.isDoneColumn() != null && command.isDoneColumn()
        );

        ColumnResult result = ColumnResult.from(kanbanColumnRepository.save(column));
        boardEventPublisher.publishBoardUpdated(boardId, currentUserId, "COLUMN_CREATED");
        return result;
    }

    @Override
    @Transactional
    public ColumnResult updateColumn(String currentUserId, String boardId, String columnId,
                                       UpdateColumnCommand command) {
        authorizationService.requireBoardExists(boardId);
        authorizationService.requireMember(boardId, currentUserId);

        KanbanColumn column = kanbanColumnRepository.findByIdAndBoardId(columnId, boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Column", columnId));

        column.updateDetails(command.title(), command.color(), command.wipLimit(), command.isDoneColumn());

        return ColumnResult.from(kanbanColumnRepository.save(column));
    }

    @Override
    @Transactional
    public ColumnResult moveColumn(String currentUserId, String boardId, String columnId,
                                     MoveColumnCommand command) {
        authorizationService.requireBoardExists(boardId);
        authorizationService.requireMember(boardId, currentUserId);

        KanbanColumn column = kanbanColumnRepository.findByIdAndBoardId(columnId, boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Column", columnId));

        String newPosition = computeNewPosition(boardId, columnId, command);
        column.moveTo(newPosition);
        ColumnResult result = ColumnResult.from(kanbanColumnRepository.save(column));
        boardEventPublisher.publishBoardUpdated(boardId, currentUserId, "COLUMN_MOVED");
        return result;
    }

    @Override
    @Transactional
    public void deleteColumn(String currentUserId, String boardId, String columnId) {
        authorizationService.requireBoardExists(boardId);
        authorizationService.requireAdmin(boardId, currentUserId);

        KanbanColumn column = kanbanColumnRepository.findByIdAndBoardId(columnId, boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Column", columnId));

        kanbanColumnRepository.delete(column);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ColumnResult> getColumns(String currentUserId, String boardId) {
        authorizationService.requireBoardExists(boardId);
        authorizationService.requireMember(boardId, currentUserId);
        return kanbanColumnRepository.findAllByBoardIdOrderByPosition(boardId).stream()
                .map(ColumnResult::from)
                .toList();
    }

    // ── helpers ──

    /**
     * Tinh vi tri moi cho cot dang keo.
     * Client chi can gui mot trong hai moc (previous/next); moc con lai duoc suy ra tu
     * thu tu hien tai cua board. Cot dang di chuyen bi loai khoi danh sach truoc khi
     * tim hang xom, neu khong "cot ke sau prev" co the chinh la no.
     * Quan trong: khong duoc dung after(prev) mot cach vo dieu kien - neu prev van con
     * cot dung sau thi vi tri sinh ra se trung, vi pham unique index uq_columns_board_position.
     */
    private String computeNewPosition(String boardId, String movingColumnId, MoveColumnCommand command) {
        if (command.previousColumnId() == null && command.nextColumnId() == null) {
            throw new IllegalArgumentException("At least one of previousColumnId or nextColumnId is required.");
        }

        List<KanbanColumn> siblings = kanbanColumnRepository.findAllByBoardIdOrderByPosition(boardId).stream()
                .filter(c -> !c.getId().equals(movingColumnId))
                .toList();

        KanbanColumn prev = null;
        KanbanColumn next = null;

        if (command.previousColumnId() != null) {
            prev = requireSibling(siblings, command.previousColumnId());
            int prevIndex = siblings.indexOf(prev);
            next = (prevIndex + 1 < siblings.size()) ? siblings.get(prevIndex + 1) : null;
        }
        if (command.nextColumnId() != null) {
            next = requireSibling(siblings, command.nextColumnId());
            if (command.previousColumnId() == null) {
                int nextIndex = siblings.indexOf(next);
                prev = (nextIndex > 0) ? siblings.get(nextIndex - 1) : null;
            }
        }

        if (prev != null && next != null) {
            return lexoRankService.between(prev.getPosition(), next.getPosition());
        }
        if (prev != null) {
            return lexoRankService.after(prev.getPosition());
        }
        return beforeFirst(next.getPosition());
    }

    private KanbanColumn requireSibling(List<KanbanColumn> siblings, String columnId) {
        return siblings.stream()
                .filter(c -> c.getId().equals(columnId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Column", columnId));
    }

    /** Sinh vi tri dung truoc cot dau tien hien tai. */
    private String beforeFirst(String position) {
        char firstChar = position.charAt(0);
        return (firstChar > 'b')
                ? String.valueOf((char) (firstChar - 1))
                : "a" + lexoRankService.initial();
    }
}
