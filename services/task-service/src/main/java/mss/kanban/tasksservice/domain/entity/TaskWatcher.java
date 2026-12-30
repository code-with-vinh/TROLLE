package mss.kanban.tasksservice.domain.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mss.kanban.tasksservice.domain.vo.TaskWatcherId;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
public class TaskWatcher {
    private TaskWatcherId id;
    private OffsetDateTime watchedAt;
}
