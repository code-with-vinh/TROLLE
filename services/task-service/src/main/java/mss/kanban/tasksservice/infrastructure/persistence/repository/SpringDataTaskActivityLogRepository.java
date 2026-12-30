package mss.kanban.tasksservice.infrastructure.persistence.repository;

import mss.kanban.tasksservice.infrastructure.persistence.entity.TaskActivityLogJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataTaskActivityLogRepository extends JpaRepository<TaskActivityLogJpaEntity, String> {
    Page<TaskActivityLogJpaEntity> findByTaskIdOrderByOccurredAtDesc(String taskId, Pageable pageable);
    Page<TaskActivityLogJpaEntity> findByBoardIdOrderByOccurredAtDesc(String boardId, Pageable pageable);
}
