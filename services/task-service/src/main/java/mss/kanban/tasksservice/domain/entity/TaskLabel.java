package mss.kanban.tasksservice.domain.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mss.kanban.tasksservice.domain.vo.TaskLabelId;

@Getter
@Setter
@NoArgsConstructor
public class TaskLabel {
    private TaskLabelId id;
}
