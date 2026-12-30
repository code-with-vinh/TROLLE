package mss.kanban.tasksservice.infrastructure.persistence.repository;

import mss.kanban.tasksservice.infrastructure.persistence.entity.LabelJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataLabelRepository extends JpaRepository<LabelJpaEntity, String> {
    List<LabelJpaEntity> findByBoardIdOrderByNameAsc(String boardId);
    Optional<LabelJpaEntity> findByIdAndBoardId(String id, String boardId);
}
