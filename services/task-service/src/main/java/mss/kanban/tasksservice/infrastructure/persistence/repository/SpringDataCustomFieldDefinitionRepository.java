package mss.kanban.tasksservice.infrastructure.persistence.repository;

import mss.kanban.tasksservice.infrastructure.persistence.entity.CustomFieldDefinitionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SpringDataCustomFieldDefinitionRepository
        extends JpaRepository<CustomFieldDefinitionJpaEntity, String> {

    List<CustomFieldDefinitionJpaEntity> findByBoardIdOrderByPositionAscNameAsc(String boardId);

    boolean existsByBoardIdAndNameIgnoreCase(String boardId, String name);

    @Query("select coalesce(max(c.position), -1) from CustomFieldDefinitionJpaEntity c where c.boardId = :boardId")
    int findMaxPosition(@Param("boardId") String boardId);
}
