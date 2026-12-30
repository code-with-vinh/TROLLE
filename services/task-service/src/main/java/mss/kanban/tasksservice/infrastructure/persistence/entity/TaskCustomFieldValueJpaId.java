package mss.kanban.tasksservice.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
public class TaskCustomFieldValueJpaId implements Serializable {

    @Column(name = "task_id", nullable = false, length = 36)
    private String taskId;

    @Column(name = "field_id", nullable = false, length = 36)
    private String fieldId;

    public TaskCustomFieldValueJpaId(String taskId, String fieldId) {
        this.taskId = taskId;
        this.fieldId = fieldId;
    }
}
