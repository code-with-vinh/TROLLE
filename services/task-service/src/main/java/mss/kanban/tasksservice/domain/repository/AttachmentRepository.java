package mss.kanban.tasksservice.domain.repository;

import mss.kanban.tasksservice.domain.entity.Attachment;

import java.util.List;
import java.util.Optional;

public interface AttachmentRepository {

    Attachment save(Attachment attachment);

    List<Attachment> findByTaskIdOrderByCreatedAtDesc(String taskId);

    Optional<Attachment> findByIdAndTaskId(String id, String taskId);

    void delete(Attachment attachment);
}
