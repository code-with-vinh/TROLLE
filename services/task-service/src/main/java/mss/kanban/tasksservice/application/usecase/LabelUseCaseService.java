package mss.kanban.tasksservice.application.usecase;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import mss.kanban.common.exception.ResourceNotFoundException;
import mss.kanban.tasksservice.application.port.in.LabelUseCase;
import mss.kanban.tasksservice.application.support.TaskAccessGuard;
import mss.kanban.tasksservice.application.support.TaskActivityLogger;
import mss.kanban.tasksservice.application.support.TaskResponseAssembler;
import mss.kanban.tasksservice.application.support.TaskTextUtils;
import mss.kanban.tasksservice.domain.aggregate.Task;
import mss.kanban.tasksservice.domain.entity.Label;
import mss.kanban.tasksservice.domain.entity.TaskLabel;
import mss.kanban.tasksservice.domain.repository.LabelRepository;
import mss.kanban.tasksservice.domain.repository.TaskLabelRepository;
import mss.kanban.tasksservice.domain.vo.TaskLabelId;
import mss.kanban.tasksservice.dto.request.CreateLabelRequest;
import mss.kanban.tasksservice.dto.request.UpdateLabelRequest;
import mss.kanban.tasksservice.dto.response.LabelResponse;
import mss.kanban.tasksservice.dto.response.TaskResponse;
import mss.kanban.tasksservice.mapper.TaskMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class LabelUseCaseService implements LabelUseCase {

    private final LabelRepository labelRepository;
    private final TaskLabelRepository taskLabelRepository;
    private final TaskAccessGuard accessGuard;
    private final TaskActivityLogger activityLogger;
    private final TaskResponseAssembler responseAssembler;
    private final TaskMapper mapper;

    @Override
    @Transactional
    public LabelResponse createLabel(CreateLabelRequest request, String actorId) {
        accessGuard.ensureBoardAccess(actorId, request.boardId());
        Label label = new Label();
        label.setBoardId(TaskTextUtils.trim(request.boardId()));
        label.setName(TaskTextUtils.requireText(request.name(), "Label name is required."));
        label.setColor(TaskTextUtils.defaultText(request.color(), "#6c757d"));
        return mapper.toLabelResponse(labelRepository.save(label));
    }

    @Override
    @mss.kanban.common.security.RequiresBoardAccess
    public List<LabelResponse> getLabels(String boardId, String actorId) {
        return labelRepository.findByBoardIdOrderByNameAsc(boardId).stream()
                .map(mapper::toLabelResponse)
                .toList();
    }

    @Override
    @Transactional
    public LabelResponse updateLabel(String labelId, UpdateLabelRequest request, String actorId) {
        Label label = findLabel(labelId);
        accessGuard.ensureBoardAccess(actorId, label.getBoardId());
        if (StringUtils.hasText(request.name())) label.setName(TaskTextUtils.trim(request.name()));
        if (StringUtils.hasText(request.color())) label.setColor(TaskTextUtils.trim(request.color()));
        return mapper.toLabelResponse(labelRepository.save(label));
    }

    @Override
    @Transactional
    public void deleteLabel(String labelId, String actorId) {
        Label label = findLabel(labelId);
        accessGuard.ensureBoardAccess(actorId, label.getBoardId());
        labelRepository.delete(label);
    }

    @Override
    @Transactional
    public TaskResponse addLabelToTask(String taskId, String labelId, String actorId, String actorName) {
        Task task = accessGuard.findAccessibleTask(taskId, actorId);
        Label label = findLabel(labelId);
        if (!Objects.equals(task.getBoardId(), label.getBoardId())) {
            throw new IllegalArgumentException("Label does not belong to the task board.");
        }
        TaskLabelId id = new TaskLabelId();
        id.setTaskId(taskId);
        id.setLabelId(labelId);
        if (!taskLabelRepository.existsById(id)) {
            TaskLabel taskLabel = new TaskLabel();
            taskLabel.setId(id);
            taskLabelRepository.save(taskLabel);
            activityLogger.log(task, actorId, actorName, "LABEL_ADDED", null, Map.of("labelId", labelId));
        }
        return responseAssembler.toTaskResponse(task);
    }

    @Override
    @Transactional
    public TaskResponse removeLabelFromTask(String taskId, String labelId, String actorId, String actorName) {
        Task task = accessGuard.findAccessibleTask(taskId, actorId);
        TaskLabelId id = new TaskLabelId();
        id.setTaskId(taskId);
        id.setLabelId(labelId);
        taskLabelRepository.deleteById(id);
        activityLogger.log(task, actorId, actorName, "LABEL_REMOVED", Map.of("labelId", labelId), null);
        return responseAssembler.toTaskResponse(task);
    }

    private Label findLabel(String labelId) {
        return labelRepository.findById(labelId)
                .orElseThrow(() -> new ResourceNotFoundException("Label not found: " + labelId));
    }
}
