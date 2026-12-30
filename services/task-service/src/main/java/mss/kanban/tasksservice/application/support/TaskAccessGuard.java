package mss.kanban.tasksservice.application.support;

import lombok.RequiredArgsConstructor;
import mss.kanban.common.exception.AccessDeniedException;
import mss.kanban.common.exception.ResourceNotFoundException;
import mss.kanban.tasksservice.application.port.out.BoardAccessPort;
import mss.kanban.tasksservice.domain.aggregate.Task;
import mss.kanban.tasksservice.domain.repository.TaskRepository;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Centralizes board-access authorization and task lookups for task use cases.
 */
@Component
@RequiredArgsConstructor
public class TaskAccessGuard {

    private final TaskRepository taskRepository;
    private final BoardAccessPort boardAccessPort;

    public Task findActiveTask(String taskId) {
        return taskRepository.findByIdAndDeletedAtIsNull(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + taskId));
    }

    public Task findAccessibleTask(String taskId, String actorId) {
        Task task = findActiveTask(taskId);
        ensureBoardAccess(actorId, task.getBoardId());
        return task;
    }

    public void ensureBoardAccess(String actorId, String boardId) {
        if (!StringUtils.hasText(boardId)) {
            return;
        }
        if (!boardAccessPort.canViewBoard(actorId, boardId)) {
            throw new AccessDeniedException("User is not allowed to access this board.");
        }
    }

    public void ensureBoardAdmin(String actorId, String boardId) {
        if (!StringUtils.hasText(boardId)) {
            return;
        }
        if (!boardAccessPort.isBoardAdmin(actorId, boardId)) {
            throw new AccessDeniedException("Only board owners and admins are allowed to do this.");
        }
    }
}
