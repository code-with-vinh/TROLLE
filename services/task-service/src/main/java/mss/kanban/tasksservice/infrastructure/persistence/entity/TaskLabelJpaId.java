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
public class TaskLabelJpaId implements Serializable {

    @Column(name = "task_id", nullable = false, length = 36)
    private String taskId;

    @Column(name = "label_id", nullable = false, length = 36)
    private String labelId;
}
