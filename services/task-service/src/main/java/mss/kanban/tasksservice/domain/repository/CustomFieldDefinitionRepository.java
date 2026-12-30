package mss.kanban.tasksservice.domain.repository;

import mss.kanban.tasksservice.domain.entity.CustomFieldDefinition;

import java.util.List;
import java.util.Optional;

public interface CustomFieldDefinitionRepository {

    CustomFieldDefinition save(CustomFieldDefinition definition);

    List<CustomFieldDefinition> findByBoardIdOrderByPositionAscNameAsc(String boardId);

    Optional<CustomFieldDefinition> findById(String id);

    boolean existsByBoardIdAndLowerName(String boardId, String name);

    int maxPositionForBoard(String boardId);

    void delete(CustomFieldDefinition definition);
}
