package mss.kanban.tasksservice.infrastructure.persistence.repository;

import mss.kanban.tasksservice.infrastructure.persistence.entity.CommentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataCommentRepository extends JpaRepository<CommentJpaEntity, String> {
    List<CommentJpaEntity> findByTaskIdAndDeletedAtIsNullOrderByCreatedAtAsc(String taskId);
    Optional<CommentJpaEntity> findByIdAndTaskIdAndDeletedAtIsNull(String id, String taskId);
}
