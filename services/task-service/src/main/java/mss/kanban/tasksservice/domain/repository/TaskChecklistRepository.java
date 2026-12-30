package mss.kanban.tasksservice.domain.repository;

import mss.kanban.tasksservice.domain.entity.TaskChecklist;

import java.util.List;
import java.util.Optional;

public interface TaskChecklistRepository {

    TaskChecklist save(TaskChecklist checklist);

    List<TaskChecklist> findByTaskIdOrderByPositionAsc(String taskId);

    Optional<TaskChecklist> findByIdAndTaskId(String id, String taskId);

    Integer findMaxPositionByTaskId(String taskId);

    void delete(TaskChecklist checklist);
}
