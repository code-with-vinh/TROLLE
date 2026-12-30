package mss.kanban.tasksservice.application.usecase;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import mss.kanban.common.exception.ResourceNotFoundException;
import mss.kanban.tasksservice.application.port.in.ChecklistUseCase;
import mss.kanban.tasksservice.application.support.TaskAccessGuard;
import mss.kanban.tasksservice.application.support.TaskActivityLogger;
import mss.kanban.tasksservice.application.support.TaskTextUtils;
import mss.kanban.tasksservice.domain.aggregate.Task;
import mss.kanban.tasksservice.domain.entity.TaskChecklist;
import mss.kanban.tasksservice.domain.repository.TaskChecklistRepository;
import mss.kanban.tasksservice.dto.request.CreateChecklistRequest;
import mss.kanban.tasksservice.dto.request.ReorderChecklistRequest;
import mss.kanban.tasksservice.dto.request.UpdateChecklistRequest;
import mss.kanban.tasksservice.dto.response.ChecklistResponse;
import mss.kanban.tasksservice.mapper.TaskMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ChecklistUseCaseService implements ChecklistUseCase {

    private static final int POSITION_STEP = 1000;

    private final TaskChecklistRepository checklistRepository;
    private final TaskAccessGuard accessGuard;
    private final TaskActivityLogger activityLogger;
    private final TaskMapper mapper;

    @Override
    public List<ChecklistResponse> getChecklist(String taskId, String actorId) {
        accessGuard.findAccessibleTask(taskId, actorId);
        return checklistRepository.findByTaskIdOrderByPositionAsc(taskId).stream()
                .map(mapper::toChecklistResponse)
                .toList();
    }

    @Override
    @Transactional
    public ChecklistResponse createChecklist(String taskId, CreateChecklistRequest request, String actorId, String actorName) {
        Task task = accessGuard.findAccessibleTask(taskId, actorId);
        TaskChecklist checklist = new TaskChecklist();
        checklist.setTaskId(taskId);
        checklist.setTitle(TaskTextUtils.requireText(request.title(), "Checklist title is required."));
        checklist.setAssigneeId(TaskTextUtils.trimToNull(request.assigneeId()));
        checklist.setDueDate(request.dueDate());
        Integer maxPosition = checklistRepository.findMaxPositionByTaskId(taskId);
        checklist.setPosition(maxPosition == null ? POSITION_STEP : maxPosition + POSITION_STEP);
        TaskChecklist saved = checklistRepository.save(checklist);
        activityLogger.log(task, actorId, actorName, "CHECKLIST_CREATED", null, Map.of("itemId", saved.getId()));
        return mapper.toChecklistResponse(saved);
    }

    @Override
    @Transactional
    public ChecklistResponse updateChecklist(String taskId, String itemId, UpdateChecklistRequest request, String actorId, String actorName) {
        Task task = accessGuard.findAccessibleTask(taskId, actorId);
        TaskChecklist checklist = findChecklist(taskId, itemId);
        Map<String, Object> oldValue = activityLogger.checklistSnapshot(checklist);
        if (StringUtils.hasText(request.title())) checklist.setTitle(TaskTextUtils.trim(request.title()));
        if (request.done() != null) checklist.setDone(request.done());
        if (request.assigneeId() != null) checklist.setAssigneeId(TaskTextUtils.trimToNull(request.assigneeId()));
        if (request.dueDate() != null) checklist.setDueDate(request.dueDate());
        TaskChecklist saved = checklistRepository.save(checklist);
        activityLogger.log(task, actorId, actorName, "CHECKLIST_UPDATED", oldValue, activityLogger.checklistSnapshot(saved));
        return mapper.toChecklistResponse(saved);
    }

    @Override
    @Transactional
    public void deleteChecklist(String taskId, String itemId, String actorId, String actorName) {
        Task task = accessGuard.findAccessibleTask(taskId, actorId);
        TaskChecklist checklist = findChecklist(taskId, itemId);
        checklistRepository.delete(checklist);
        activityLogger.log(task, actorId, actorName, "CHECKLIST_DELETED", activityLogger.checklistSnapshot(checklist), null);
    }

    @Override
    @Transactional
    public ChecklistResponse reorderChecklist(String taskId, String itemId, ReorderChecklistRequest request, String actorId, String actorName) {
        Task task = accessGuard.findAccessibleTask(taskId, actorId);
        TaskChecklist checklist = findChecklist(taskId, itemId);
        Map<String, Object> oldValue = activityLogger.checklistSnapshot(checklist);
        checklist.setPosition(request.position());
        TaskChecklist saved = checklistRepository.save(checklist);
        activityLogger.log(task, actorId, actorName, "CHECKLIST_REORDERED", oldValue, activityLogger.checklistSnapshot(saved));
        return mapper.toChecklistResponse(saved);
    }

    private TaskChecklist findChecklist(String taskId, String itemId) {
        return checklistRepository.findByIdAndTaskId(itemId, taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Checklist item not found: " + itemId));
    }
}
