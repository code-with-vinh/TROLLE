package mss.kanban.tasksservice.infrastructure.persistence.repository;

import mss.kanban.tasksservice.infrastructure.persistence.entity.TaskJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SpringDataTaskRepository extends JpaRepository<TaskJpaEntity, String>, JpaSpecificationExecutor<TaskJpaEntity> {
    List<TaskJpaEntity> findByBoardIdAndDeletedAtIsNullOrderByColumnIdAscPositionAsc(String boardId);
    Page<TaskJpaEntity> findByBoardIdAndDeletedAtIsNotNullOrderByDeletedAtDesc(String boardId, Pageable pageable);
    List<TaskJpaEntity> findByColumnIdAndDeletedAtIsNullOrderByPositionAsc(String columnId);
    Optional<TaskJpaEntity> findByIdAndDeletedAtIsNull(String id);
    long countByColumnIdAndDeletedAtIsNull(String columnId);

    @Query("select max(t.position) from TaskJpaEntity t where t.columnId = :columnId and t.deletedAt is null")
    String findMaxPositionByColumnId(@Param("columnId") String columnId);
}
