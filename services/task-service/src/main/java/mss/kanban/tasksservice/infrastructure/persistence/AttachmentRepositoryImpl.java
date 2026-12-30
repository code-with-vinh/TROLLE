package mss.kanban.tasksservice.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.tasksservice.domain.entity.Attachment;
import mss.kanban.tasksservice.domain.repository.AttachmentRepository;
import mss.kanban.tasksservice.infrastructure.persistence.repository.SpringDataAttachmentRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class AttachmentRepositoryImpl implements AttachmentRepository {

    private final SpringDataAttachmentRepository delegate;
    private final TaskPersistenceMapper mapper;

    @Override
    public Attachment save(Attachment attachment) {
        return mapper.toDomain(delegate.save(mapper.toJpa(attachment)));
    }

    @Override
    public List<Attachment> findByTaskIdOrderByCreatedAtDesc(String taskId) {
        return delegate.findByTaskIdOrderByCreatedAtDesc(taskId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Attachment> findByIdAndTaskId(String id, String taskId) {
        return delegate.findByIdAndTaskId(id, taskId).map(mapper::toDomain);
    }

    @Override
    public void delete(Attachment attachment) {
        delegate.delete(mapper.toJpa(attachment));
    }
}
