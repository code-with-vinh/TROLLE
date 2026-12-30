package mss.kanban.tasksservice.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.tasksservice.domain.entity.TaskActivityLog;
import mss.kanban.tasksservice.domain.repository.TaskActivityLogRepository;
import mss.kanban.tasksservice.infrastructure.persistence.repository.SpringDataTaskActivityLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class TaskActivityLogRepositoryImpl implements TaskActivityLogRepository {

    private final SpringDataTaskActivityLogRepository delegate;
    private final TaskPersistenceMapper mapper;

    @Override
    public TaskActivityLog save(TaskActivityLog activity) {
        return mapper.toDomain(delegate.save(mapper.toJpa(activity)));
    }

    @Override
    public Page<TaskActivityLog> findByTaskIdOrderByOccurredAtDesc(String taskId, Pageable pageable) {
        return delegate.findByTaskIdOrderByOccurredAtDesc(taskId, pageable).map(mapper::toDomain);
    }

    @Override
    public Page<TaskActivityLog> findByBoardIdOrderByOccurredAtDesc(String boardId, Pageable pageable) {
        return delegate.findByBoardIdOrderByOccurredAtDesc(boardId, pageable).map(mapper::toDomain);
    }
}
