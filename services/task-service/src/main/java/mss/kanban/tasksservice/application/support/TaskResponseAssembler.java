package mss.kanban.tasksservice.application.support;

import lombok.RequiredArgsConstructor;
import mss.kanban.tasksservice.domain.aggregate.Task;
import mss.kanban.tasksservice.domain.entity.TaskChecklist;
import mss.kanban.tasksservice.domain.entity.TaskLabel;
import mss.kanban.tasksservice.domain.repository.LabelRepository;
import mss.kanban.tasksservice.domain.repository.TaskChecklistRepository;
import mss.kanban.tasksservice.domain.repository.TaskLabelRepository;
import mss.kanban.tasksservice.domain.repository.TaskWatcherRepository;
import mss.kanban.tasksservice.dto.response.LabelResponse;
import mss.kanban.tasksservice.dto.response.TaskResponse;
import mss.kanban.tasksservice.mapper.TaskMapper;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Assembles a full {@link TaskResponse} by aggregating labels, checklist progress and watcher count.
 */
@Component
@RequiredArgsConstructor
public class TaskResponseAssembler {

    private final TaskLabelRepository taskLabelRepository;
    private final LabelRepository labelRepository;
    private final TaskChecklistRepository checklistRepository;
    private final TaskWatcherRepository watcherRepository;
    private final TaskMapper mapper;

    public TaskResponse toTaskResponse(Task task) {
        List<TaskLabel> taskLabels = taskLabelRepository.findByIdTaskId(task.getId());
        List<String> labelIds = taskLabels.stream().map(taskLabel -> taskLabel.getId().getLabelId()).toList();
        List<LabelResponse> labels = labelIds.isEmpty()
                ? List.of()
                : labelRepository.findAllById(labelIds).stream().map(mapper::toLabelResponse).toList();
        List<TaskChecklist> checklists = checklistRepository.findByTaskIdOrderByPositionAsc(task.getId());
        long done = checklists.stream().filter(TaskChecklist::isDone).count();
        long watcherCount = watcherRepository.countByIdTaskId(task.getId());
        return mapper.toTaskResponse(task, labels, done, checklists.size(), watcherCount);
    }
}
