package mss.kanban.tasksservice.domain.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
public class TaskChecklist {
    private String id;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private String taskId;
    private String title;
    private boolean done = false;
    private Integer position;
    private String assigneeId;
    private OffsetDateTime dueDate;
}
