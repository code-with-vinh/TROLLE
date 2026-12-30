package mss.kanban.tasksservice.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.tasksservice.domain.entity.TaskChecklist;
import mss.kanban.tasksservice.domain.repository.TaskChecklistRepository;
import mss.kanban.tasksservice.infrastructure.persistence.repository.SpringDataTaskChecklistRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class TaskChecklistRepositoryImpl implements TaskChecklistRepository {

    private final SpringDataTaskChecklistRepository delegate;
    private final TaskPersistenceMapper mapper;

    @Override
    public TaskChecklist save(TaskChecklist checklist) {
        return mapper.toDomain(delegate.save(mapper.toJpa(checklist)));
    }

    @Override
    public List<TaskChecklist> findByTaskIdOrderByPositionAsc(String taskId) {
        return delegate.findByTaskIdOrderByPositionAsc(taskId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<TaskChecklist> findByIdAndTaskId(String id, String taskId) {
        return delegate.findByIdAndTaskId(id, taskId).map(mapper::toDomain);
    }

    @Override
    public Integer findMaxPositionByTaskId(String taskId) {
        return delegate.findMaxPositionByTaskId(taskId);
    }

    @Override
    public void delete(TaskChecklist checklist) {
        delegate.delete(mapper.toJpa(checklist));
    }
}
