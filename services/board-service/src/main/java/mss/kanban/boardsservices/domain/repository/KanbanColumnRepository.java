package mss.kanban.boardsservices.domain.repository;

import mss.kanban.boardsservices.domain.entity.KanbanColumn;

import java.util.List;
import java.util.Optional;

public interface KanbanColumnRepository {

    KanbanColumn save(KanbanColumn column);

    List<KanbanColumn> findAllByBoardIdOrderByPosition(String boardId);

    Optional<KanbanColumn> findByIdAndBoardId(String id, String boardId);

    long countByBoardId(String boardId);

    boolean existsByBoardId(String boardId);

    void delete(KanbanColumn column);
}
