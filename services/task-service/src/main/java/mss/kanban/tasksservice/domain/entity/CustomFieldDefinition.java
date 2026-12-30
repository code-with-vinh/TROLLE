package mss.kanban.tasksservice.domain.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * A board-scoped custom field that tasks on that board can carry a value for.
 */
@Getter
@Setter
@NoArgsConstructor
public class CustomFieldDefinition {
    private String id;
    private String boardId;
    private String name;
    private String fieldType;
    private List<String> options = List.of();
    private boolean showOnCard = false;
    private int position = 0;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
