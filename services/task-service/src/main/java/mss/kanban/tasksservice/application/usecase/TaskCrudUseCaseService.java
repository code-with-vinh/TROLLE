package mss.kanban.tasksservice.application.usecase;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import mss.kanban.common.exception.ResourceNotFoundException;
import mss.kanban.event.task.TaskAssignedEvent;
import mss.kanban.event.task.TaskCreatedEvent;
import mss.kanban.event.task.TaskMovedEvent;
import mss.kanban.tasksservice.application.port.in.TaskCrudUseCase;
import mss.kanban.tasksservice.application.port.out.BoardAccessPort;
import mss.kanban.tasksservice.application.port.out.TaskEventPublisherPort;
import mss.kanban.tasksservice.application.support.AutomationEngine;
import mss.kanban.tasksservice.application.support.TaskAccessGuard;
import mss.kanban.tasksservice.application.support.TaskActivityLogger;
import mss.kanban.tasksservice.application.support.TaskResponseAssembler;
import mss.kanban.tasksservice.application.support.TaskTextUtils;
import mss.kanban.tasksservice.domain.aggregate.Task;
import mss.kanban.tasksservice.domain.repository.TaskRepository;
import mss.kanban.tasksservice.dto.request.AssignTaskRequest;
import mss.kanban.tasksservice.dto.request.CreateTaskRequest;
import mss.kanban.tasksservice.dto.request.MoveTaskRequest;
import mss.kanban.tasksservice.dto.request.ReorderTaskRequest;
import mss.kanban.tasksservice.dto.request.UpdateTaskRequest;
import mss.kanban.tasksservice.dto.response.TaskResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TaskCrudUseCaseService implements TaskCrudUseCase {

    private static final int POSITION_STEP = 1000;

    private final TaskRepository taskRepository;
    private final TaskAccessGuard accessGuard;
    private final TaskActivityLogger activityLogger;
    private final TaskResponseAssembler responseAssembler;
    private final TaskEventPublisherPort taskEventPublisher;
    private final BoardAccessPort boardAccessPort;
    private final AutomationEngine automationEngine;

    @Override
    @Transactional
    public TaskResponse createTask(CreateTaskRequest request, String actorId, String actorName) {
        accessGuard.ensureBoardAccess(actorId, request.boardId());
        if (request.dueDate() != null && request.dueDate().toLocalDate().isBefore(java.time.OffsetDateTime.now().toLocalDate())) {
            throw new IllegalArgumentException("Due date cannot be in the past.");
        }
        Task task = Task.create(
                request.boardId(),
                request.columnId(),
                request.title(),
                request.description(),
                request.priority(),
                request.startDate(),
                request.dueDate(),
                request.estimatedHours(),
                request.actualHours(),
                request.assigneeId(),
                actorId,
                request.storyPoints(),
                Boolean.TRUE.equals(request.blocked()),
                request.blockedReason(),
                nextTaskPosition(TaskTextUtils.trim(request.columnId()))
        );

        Task saved = taskRepository.save(task);
        activityLogger.log(saved, actorId, actorName, "TASK_CREATED", null, activityLogger.snapshot(saved));
        taskEventPublisher.publishTaskCreated(TaskCreatedEvent.builder()
                .taskId(saved.getId())
                .taskTitle(saved.getTitle())
                .boardId(saved.getBoardId())
                .columnId(saved.getColumnId())
                .createdById(actorId)
                .createdByName(actorName)
                .occurredAt(LocalDateTime.now())
                .build());
        Task result = automationEngine.onTaskCreated(saved);
        return responseAssembler.toTaskResponse(result);
    }

    @Override
    public List<TaskResponse> getTasks(String boardId, String columnId, String actorId) {
        List<Task> tasks;
        if (StringUtils.hasText(columnId)) {
            tasks = taskRepository.findByColumnIdAndDeletedAtIsNullOrderByPositionAsc(columnId);
        } else if (StringUtils.hasText(boardId)) {
            tasks = taskRepository.findByBoardIdAndDeletedAtIsNullOrderByColumnIdAscPositionAsc(boardId);
        } else {
            throw new IllegalArgumentException("boardId or columnId is required.");
        }
        accessGuard.ensureBoardAccess(actorId, StringUtils.hasText(boardId) ? boardId : firstBoardId(tasks));
        return tasks.stream().map(responseAssembler::toTaskResponse).toList();
    }

    @Override
    public TaskResponse getTask(String taskId, String actorId) {
        return responseAssembler.toTaskResponse(accessGuard.findAccessibleTask(taskId, actorId));
    }

    @Override
    @Transactional
    public TaskResponse updateTask(String taskId, UpdateTaskRequest request, String actorId, String actorName) {
        Task task = accessGuard.findAccessibleTask(taskId, actorId);
        if (request.dueDate() != null && !request.dueDate().equals(task.getDueDate())) {
            if (request.dueDate().toLocalDate().isBefore(java.time.OffsetDateTime.now().toLocalDate())) {
                throw new IllegalArgumentException("Due date cannot be in the past.");
            }
        }
        Map<String, Object> oldValue = activityLogger.snapshot(task);
        task.updateDetails(
                request.title(),
                request.description(),
                request.priority(),
                request.startDate(),
                request.dueDate(),
                request.estimatedHours(),
                request.actualHours(),
                request.storyPoints(),
                request.blocked(),
                request.blockedReason()
        );
        Task saved = taskRepository.save(task);
        activityLogger.log(saved, actorId, actorName, "TASK_UPDATED", oldValue, activityLogger.snapshot(saved));
        return responseAssembler.toTaskResponse(saved);
    }

    @Override
    @Transactional
    public void deleteTask(String taskId, String actorId, String actorName) {
        Task task = accessGuard.findAccessibleTask(taskId, actorId);
        Map<String, Object> oldValue = activityLogger.snapshot(task);
        task.softDelete(OffsetDateTime.now());
        taskRepository.save(task);
        activityLogger.log(task, actorId, actorName, "TASK_DELETED", oldValue, activityLogger.snapshot(task));
    }

    @Override
    @Transactional
    public TaskResponse restoreTask(String taskId, String actorId, String actorName) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + taskId));
        accessGuard.ensureBoardAccess(actorId, task.getBoardId());
        Map<String, Object> oldValue = activityLogger.snapshot(task);
        task.restore(nextTaskPosition(task.getColumnId()));
        Task saved = taskRepository.save(task);
        activityLogger.log(saved, actorId, actorName, "TASK_RESTORED", oldValue, activityLogger.snapshot(saved));
        return responseAssembler.toTaskResponse(saved);
    }

    @Override
    @Transactional
    public TaskResponse moveTask(String taskId, MoveTaskRequest request, String actorId, String actorName) {
        Task task = accessGuard.findAccessibleTask(taskId, actorId);
        Map<String, Object> oldValue = activityLogger.snapshot(task);
        String oldColumnId = task.getColumnId();
        String targetColumnId = TaskTextUtils.trim(request.columnId());
        task.moveTo(targetColumnId, resolveRequestedPosition(
                targetColumnId, taskId, request.position(), request.previousTaskId(), request.nextTaskId()));
        Task saved = taskRepository.save(task);
        activityLogger.log(saved, actorId, actorName, "TASK_MOVED", oldValue, activityLogger.snapshot(saved));
        taskEventPublisher.publishTaskMoved(TaskMovedEvent.builder()
                .taskId(saved.getId())
                .taskTitle(saved.getTitle())
                .boardId(saved.getBoardId())
                .fromColumnId(oldColumnId)
                .toColumnId(saved.getColumnId())
                .movedById(actorId)
                .movedByName(actorName)
                .occurredAt(LocalDateTime.now())
                .build());
        automationEngine.onTaskMoved(saved, targetColumnId);
        return responseAssembler.toTaskResponse(saved);
    }

    @Override
    @Transactional
    public TaskResponse reorderTask(String taskId, ReorderTaskRequest request, String actorId, String actorName) {
        Task task = accessGuard.findAccessibleTask(taskId, actorId);
        Map<String, Object> oldValue = activityLogger.snapshot(task);
        task.reorder(resolveRequestedPosition(
                task.getColumnId(), taskId, request.position(), request.previousTaskId(), request.nextTaskId()));
        Task saved = taskRepository.save(task);
        activityLogger.log(saved, actorId, actorName, "TASK_REORDERED", oldValue, activityLogger.snapshot(saved));
        return responseAssembler.toTaskResponse(saved);
    }

    @Override
    @Transactional
    public TaskResponse assignTask(String taskId, AssignTaskRequest request, String actorId, String actorName) {
        Task task = accessGuard.findAccessibleTask(taskId, actorId);
        Map<String, Object> oldValue = activityLogger.snapshot(task);
        task.assignTo(request.assigneeId());
        Task saved = taskRepository.save(task);
        activityLogger.log(saved, actorId, actorName, "TASK_ASSIGNED", oldValue, activityLogger.snapshot(saved));
        taskEventPublisher.publishTaskAssigned(TaskAssignedEvent.builder()
                .taskId(saved.getId())
                .taskTitle(saved.getTitle())
                .boardId(saved.getBoardId())
                .assigneeId(saved.getAssigneeId())
                .assigneeName(request.assigneeName())
                .assignedById(actorId)
                .assignedByName(actorName)
                .occurredAt(LocalDateTime.now())
                .build());
        return responseAssembler.toTaskResponse(saved);
    }

    @Override
    @Transactional
    public TaskResponse unassignTask(String taskId, String actorId, String actorName) {
        Task task = accessGuard.findAccessibleTask(taskId, actorId);
        Map<String, Object> oldValue = activityLogger.snapshot(task);
        task.unassign();
        Task saved = taskRepository.save(task);
        activityLogger.log(saved, actorId, actorName, "TASK_UNASSIGNED", oldValue, activityLogger.snapshot(saved));
        return responseAssembler.toTaskResponse(saved);
    }

    @Override
    public Page<TaskResponse> searchTasks(String boardId, String keyword, String assigneeId, String priority, String labelId,
                                          OffsetDateTime dueFrom, OffsetDateTime dueTo, Boolean blocked, String actorId, Pageable pageable) {
        accessGuard.ensureBoardAccess(actorId, boardId);
        return taskRepository.search(boardId, keyword, assigneeId, priority, labelId, dueFrom, dueTo, blocked, pageable)
                .map(responseAssembler::toTaskResponse);
    }

    @Override
    public Page<TaskResponse> getDeletedTasks(String boardId, String actorId, Pageable pageable) {
        accessGuard.ensureBoardAccess(actorId, boardId);
        return taskRepository.findDeletedByBoardId(boardId, pageable)
                .map(responseAssembler::toTaskResponse);
    }

    @Override
    public List<TaskResponse> getPublicTasks(String boardId) {
        if (!StringUtils.hasText(boardId) || !boardAccessPort.isPublicBoard(boardId)) {
            throw new ResourceNotFoundException("Public board not found: " + boardId);
        }
        return taskRepository.findByBoardIdAndDeletedAtIsNullOrderByColumnIdAscPositionAsc(boardId).stream()
                .map(responseAssembler::toTaskResponse)
                .toList();
    }

    private String firstBoardId(List<Task> tasks) {
        return tasks.isEmpty() ? null : tasks.getFirst().getBoardId();
    }

    private String nextTaskPosition(String columnId) {
        String maxPosition = taskRepository.findMaxPositionByColumnId(columnId);
        long next = StringUtils.hasText(maxPosition)
                ? TaskPositions.decode(maxPosition) + TaskPositions.STEP
                : TaskPositions.STEP;
        return TaskPositions.encode(next);
    }

    /**
     * Uu tien position do client gui thang (client cu); neu khong co thi tinh tu hai
     * card ke ben; khong co gi ca thi day xuong cuoi cot.
     */
    private String resolveRequestedPosition(String columnId, String movingTaskId, String explicitPosition,
                                            String previousTaskId, String nextTaskId) {
        if (StringUtils.hasText(explicitPosition)) {
            return TaskTextUtils.trim(explicitPosition);
        }
        if (StringUtils.hasText(previousTaskId) || StringUtils.hasText(nextTaskId)) {
            return resolvePosition(columnId, movingTaskId, previousTaskId, nextTaskId);
        }
        return nextTaskPosition(columnId);
    }

    /**
     * Tinh position cho task duoc tha vao giua hai card.
     * Client chi gui id cua hai card ke ben (mot trong hai co the null khi tha o dau
     * hoac cuoi cot); server tu suy ra rank. De frontend tu tinh se de sinh ra gia tri
     * trung, vi pham unique index uq_tasks_column_position_active.
     */
    private String resolvePosition(String columnId, String movingTaskId,
                                   String previousTaskId, String nextTaskId) {
        List<Task> siblings = taskRepository.findByColumnIdAndDeletedAtIsNullOrderByPositionAsc(columnId).stream()
                .filter(t -> !t.getId().equals(movingTaskId))
                .toList();
        if (siblings.isEmpty()) {
            return TaskPositions.encode(TaskPositions.STEP);
        }

        int insertIndex = siblings.size();
        if (StringUtils.hasText(previousTaskId)) {
            insertIndex = indexOfTask(siblings, previousTaskId) + 1;
        } else if (StringUtils.hasText(nextTaskId)) {
            insertIndex = indexOfTask(siblings, nextTaskId);
        }

        long lower = (insertIndex == 0) ? 0L : TaskPositions.decode(siblings.get(insertIndex - 1).getPosition());
        long upper = (insertIndex >= siblings.size())
                ? lower + 2L * TaskPositions.STEP
                : TaskPositions.decode(siblings.get(insertIndex).getPosition());

        long mid = TaskPositions.midpoint(lower, upper);
        if (mid > 0) {
            return TaskPositions.encode(mid);
        }
        // Hai card sat nhau khong con khe -> danh so lai ca cot roi chen vao.
        return rebalanceAndInsert(siblings, insertIndex);
    }

    private int indexOfTask(List<Task> siblings, String taskId) {
        for (int i = 0; i < siblings.size(); i++) {
            if (siblings.get(i).getId().equals(taskId)) {
                return i;
            }
        }
        throw new ResourceNotFoundException("Task not found in target column: " + taskId);
    }

    /**
     * Giai phong khe bang cach danh so lai toan bo cot theo buoc STEP.
     * Cac task duoc day len mot vung rank cao va trong truoc, roi moi ha ve gia tri
     * cuoi cung - lam mot lan se va cham voi chinh cac hang cu vi unique index kiem tra
     * ngay tren tung cau lenh UPDATE.
     */
    private String rebalanceAndInsert(List<Task> siblings, int insertIndex) {
        long parking = TaskPositions.decode(siblings.get(siblings.size() - 1).getPosition())
                + TaskPositions.STEP * (siblings.size() + 2L);
        for (int i = 0; i < siblings.size(); i++) {
            siblings.get(i).reorder(TaskPositions.encode(parking + i * TaskPositions.STEP));
            taskRepository.save(siblings.get(i));
        }
        taskRepository.flush();

        for (int i = 0; i < siblings.size(); i++) {
            long slot = (i < insertIndex) ? (i + 1L) : (i + 2L);
            siblings.get(i).reorder(TaskPositions.encode(slot * TaskPositions.STEP));
            taskRepository.save(siblings.get(i));
        }
        taskRepository.flush();

        return TaskPositions.encode((insertIndex + 1L) * TaskPositions.STEP);
    }
}
