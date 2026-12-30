package mss.kanban.tasksservice.domain.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * The value a specific task holds for a specific custom field definition.
 */
@Getter
@Setter
@NoArgsConstructor
public class TaskCustomFieldValue {
    private String taskId;
    private String fieldId;
    private String value;
    private OffsetDateTime updatedAt;
}
