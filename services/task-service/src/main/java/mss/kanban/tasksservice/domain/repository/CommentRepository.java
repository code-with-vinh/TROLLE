package mss.kanban.tasksservice.domain.repository;

import mss.kanban.tasksservice.domain.entity.Comment;

import java.util.List;
import java.util.Optional;

public interface CommentRepository {

    Comment save(Comment comment);

    List<Comment> findByTaskIdAndDeletedAtIsNullOrderByCreatedAtAsc(String taskId);

    Optional<Comment> findByIdAndTaskIdAndDeletedAtIsNull(String id, String taskId);
}
