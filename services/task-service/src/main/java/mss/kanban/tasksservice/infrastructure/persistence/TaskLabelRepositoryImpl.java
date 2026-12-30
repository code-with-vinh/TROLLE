package mss.kanban.tasksservice.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.tasksservice.domain.entity.TaskLabel;
import mss.kanban.tasksservice.domain.repository.TaskLabelRepository;
import mss.kanban.tasksservice.domain.vo.TaskLabelId;
import mss.kanban.tasksservice.infrastructure.persistence.repository.SpringDataTaskLabelRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class TaskLabelRepositoryImpl implements TaskLabelRepository {

    private final SpringDataTaskLabelRepository delegate;
    private final TaskPersistenceMapper mapper;

    @Override
    public boolean existsById(TaskLabelId id) {
        return delegate.existsById(mapper.toJpa(id));
    }

    @Override
    public TaskLabel save(TaskLabel taskLabel) {
        return mapper.toDomain(delegate.save(mapper.toJpa(taskLabel)));
    }

    @Override
    public void deleteById(TaskLabelId id) {
        delegate.deleteById(mapper.toJpa(id));
    }

    @Override
    public List<TaskLabel> findByIdTaskId(String taskId) {
        return delegate.findByIdTaskId(taskId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<TaskLabel> findByIdTaskIdIn(List<String> taskIds) {
        return delegate.findByIdTaskIdIn(taskIds).stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteByIdTaskId(String taskId) {
        delegate.deleteByIdTaskId(taskId);
    }
}
