package mss.kanban.tasksservice.domain.repository;

import mss.kanban.tasksservice.domain.entity.TaskLabel;
import mss.kanban.tasksservice.domain.vo.TaskLabelId;

import java.util.List;

public interface TaskLabelRepository {

    boolean existsById(TaskLabelId id);

    TaskLabel save(TaskLabel taskLabel);

    void deleteById(TaskLabelId id);

    List<TaskLabel> findByIdTaskId(String taskId);

    List<TaskLabel> findByIdTaskIdIn(List<String> taskIds);

    void deleteByIdTaskId(String taskId);
}
