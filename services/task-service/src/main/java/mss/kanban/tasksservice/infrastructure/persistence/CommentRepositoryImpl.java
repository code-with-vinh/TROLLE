package mss.kanban.tasksservice.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.tasksservice.domain.entity.Comment;
import mss.kanban.tasksservice.domain.repository.CommentRepository;
import mss.kanban.tasksservice.infrastructure.persistence.repository.SpringDataCommentRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CommentRepositoryImpl implements CommentRepository {

    private final SpringDataCommentRepository delegate;
    private final TaskPersistenceMapper mapper;

    @Override
    public Comment save(Comment comment) {
        return mapper.toDomain(delegate.save(mapper.toJpa(comment)));
    }

    @Override
    public List<Comment> findByTaskIdAndDeletedAtIsNullOrderByCreatedAtAsc(String taskId) {
        return delegate.findByTaskIdAndDeletedAtIsNullOrderByCreatedAtAsc(taskId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Comment> findByIdAndTaskIdAndDeletedAtIsNull(String id, String taskId) {
        return delegate.findByIdAndTaskIdAndDeletedAtIsNull(id, taskId).map(mapper::toDomain);
    }
}
