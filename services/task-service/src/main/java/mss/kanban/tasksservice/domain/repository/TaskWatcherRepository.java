package mss.kanban.tasksservice.domain.repository;

import mss.kanban.tasksservice.domain.entity.TaskWatcher;
import mss.kanban.tasksservice.domain.vo.TaskWatcherId;

import java.util.List;
import java.util.Optional;

public interface TaskWatcherRepository {

    Optional<TaskWatcher> findById(TaskWatcherId id);

    TaskWatcher save(TaskWatcher watcher);

    void deleteById(TaskWatcherId id);

    List<TaskWatcher> findByIdTaskId(String taskId);

    long countByIdTaskId(String taskId);
}
