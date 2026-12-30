package mss.kanban.tasksservice.infrastructure.persistence.repository;

import mss.kanban.tasksservice.infrastructure.persistence.entity.AttachmentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataAttachmentRepository extends JpaRepository<AttachmentJpaEntity, String> {
    List<AttachmentJpaEntity> findByTaskIdOrderByCreatedAtDesc(String taskId);
    Optional<AttachmentJpaEntity> findByIdAndTaskId(String id, String taskId);
}
