package mss.kanban.tasksservice.infrastructure.persistence.repository;

import mss.kanban.tasksservice.infrastructure.persistence.entity.TaskChecklistJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SpringDataTaskChecklistRepository extends JpaRepository<TaskChecklistJpaEntity, String> {
    List<TaskChecklistJpaEntity> findByTaskIdOrderByPositionAsc(String taskId);
    Optional<TaskChecklistJpaEntity> findByIdAndTaskId(String id, String taskId);

    @Query("select max(c.position) from TaskChecklistJpaEntity c where c.taskId = :taskId")
    Integer findMaxPositionByTaskId(@Param("taskId") String taskId);
}
