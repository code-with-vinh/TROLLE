package mss.kanban.tasksservice.domain.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
public class TaskActivityLog {
    private String id;
    private String taskId;
    private String boardId;
    private String actorId;
    private String actorName;
    private String action;
    private Map<String, Object> oldValue;
    private Map<String, Object> newValue;
    private OffsetDateTime occurredAt;
}
