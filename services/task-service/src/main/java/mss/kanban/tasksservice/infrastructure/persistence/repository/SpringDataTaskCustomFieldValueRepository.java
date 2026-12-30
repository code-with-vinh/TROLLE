package mss.kanban.tasksservice.infrastructure.persistence.repository;

import mss.kanban.tasksservice.infrastructure.persistence.entity.TaskCustomFieldValueJpaEntity;
import mss.kanban.tasksservice.infrastructure.persistence.entity.TaskCustomFieldValueJpaId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataTaskCustomFieldValueRepository
        extends JpaRepository<TaskCustomFieldValueJpaEntity, TaskCustomFieldValueJpaId> {

    List<TaskCustomFieldValueJpaEntity> findByIdTaskId(String taskId);

    void deleteByIdTaskIdAndIdFieldId(String taskId, String fieldId);
}
