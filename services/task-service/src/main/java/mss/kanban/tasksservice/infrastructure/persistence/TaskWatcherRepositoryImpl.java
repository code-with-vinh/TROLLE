package mss.kanban.tasksservice.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.tasksservice.domain.entity.TaskWatcher;
import mss.kanban.tasksservice.domain.vo.TaskWatcherId;
import mss.kanban.tasksservice.infrastructure.persistence.repository.SpringDataTaskWatcherRepository;
import mss.kanban.tasksservice.domain.repository.TaskWatcherRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class TaskWatcherRepositoryImpl implements TaskWatcherRepository {

    private final SpringDataTaskWatcherRepository delegate;
    private final TaskPersistenceMapper mapper;

    @Override
    public Optional<TaskWatcher> findById(TaskWatcherId id) {
        return delegate.findById(mapper.toJpa(id)).map(mapper::toDomain);
    }

    @Override
    public TaskWatcher save(TaskWatcher watcher) {
        return mapper.toDomain(delegate.save(mapper.toJpa(watcher)));
    }

    @Override
    public void deleteById(TaskWatcherId id) {
        delegate.deleteById(mapper.toJpa(id));
    }

    @Override
    public List<TaskWatcher> findByIdTaskId(String taskId) {
        return delegate.findByIdTaskId(taskId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public long countByIdTaskId(String taskId) {
        return delegate.countByIdTaskId(taskId);
    }
}
