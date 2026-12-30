package mss.kanban.tasksservice.infrastructure.persistence.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "task_labels")
@Getter
@Setter
@NoArgsConstructor
public class TaskLabelJpaEntity {

    @EmbeddedId
    private TaskLabelJpaId id;
}
