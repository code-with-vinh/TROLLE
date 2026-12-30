package mss.kanban.tasksservice.infrastructure.persistence.repository;

import mss.kanban.tasksservice.infrastructure.persistence.entity.TaskLabelJpaEntity;
import mss.kanban.tasksservice.infrastructure.persistence.entity.TaskLabelJpaId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataTaskLabelRepository extends JpaRepository<TaskLabelJpaEntity, TaskLabelJpaId> {
    List<TaskLabelJpaEntity> findByIdTaskId(String taskId);
    List<TaskLabelJpaEntity> findByIdTaskIdIn(List<String> taskIds);
    void deleteByIdTaskId(String taskId);
}
