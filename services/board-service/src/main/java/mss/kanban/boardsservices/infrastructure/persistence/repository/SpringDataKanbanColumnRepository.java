package mss.kanban.boardsservices.infrastructure.persistence.repository;

import mss.kanban.boardsservices.infrastructure.persistence.entity.KanbanColumnJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataKanbanColumnRepository extends JpaRepository<KanbanColumnJpaEntity, String> {
    List<KanbanColumnJpaEntity> findAllByBoardIdOrderByPosition(String boardId);
    Optional<KanbanColumnJpaEntity> findByIdAndBoardId(String id, String boardId);
    long countByBoardId(String boardId);
    boolean existsByBoardId(String boardId);
}
