package mss.kanban.tasksservice.infrastructure.persistence.repository;

import mss.kanban.tasksservice.infrastructure.persistence.entity.TaskWatcherJpaEntity;
import mss.kanban.tasksservice.infrastructure.persistence.entity.TaskWatcherJpaId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataTaskWatcherRepository extends JpaRepository<TaskWatcherJpaEntity, TaskWatcherJpaId> {
    List<TaskWatcherJpaEntity> findByIdTaskId(String taskId);
    long countByIdTaskId(String taskId);
}
