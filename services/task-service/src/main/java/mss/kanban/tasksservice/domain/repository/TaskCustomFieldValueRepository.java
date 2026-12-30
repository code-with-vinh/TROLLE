package mss.kanban.tasksservice.domain.repository;

import mss.kanban.tasksservice.domain.entity.TaskCustomFieldValue;

import java.util.List;
import java.util.Optional;

public interface TaskCustomFieldValueRepository {

    TaskCustomFieldValue save(TaskCustomFieldValue value);

    List<TaskCustomFieldValue> findByTaskId(String taskId);

    Optional<TaskCustomFieldValue> findByTaskIdAndFieldId(String taskId, String fieldId);

    void deleteByTaskIdAndFieldId(String taskId, String fieldId);
}
