package mss.kanban.tasksservice.application.port.in;

import mss.kanban.tasksservice.dto.request.AssignTaskRequest;
import mss.kanban.tasksservice.dto.request.CreateTaskRequest;
import mss.kanban.tasksservice.dto.request.MoveTaskRequest;
import mss.kanban.tasksservice.dto.request.ReorderTaskRequest;
import mss.kanban.tasksservice.dto.request.UpdateTaskRequest;
import mss.kanban.tasksservice.dto.response.TaskResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.OffsetDateTime;
import java.util.List;

public interface TaskCrudUseCase {
    TaskResponse createTask(CreateTaskRequest request, String actorId, String actorName);
    List<TaskResponse> getTasks(String boardId, String columnId, String actorId);
    TaskResponse getTask(String taskId, String actorId);
    TaskResponse updateTask(String taskId, UpdateTaskRequest request, String actorId, String actorName);
    void deleteTask(String taskId, String actorId, String actorName);
    TaskResponse restoreTask(String taskId, String actorId, String actorName);
    TaskResponse moveTask(String taskId, MoveTaskRequest request, String actorId, String actorName);
    TaskResponse reorderTask(String taskId, ReorderTaskRequest request, String actorId, String actorName);
    TaskResponse assignTask(String taskId, AssignTaskRequest request, String actorId, String actorName);
    TaskResponse unassignTask(String taskId, String actorId, String actorName);
    Page<TaskResponse> searchTasks(String boardId, String keyword, String assigneeId, String priority, String labelId,
                                   OffsetDateTime dueFrom, OffsetDateTime dueTo, Boolean blocked, String actorId, Pageable pageable);
    Page<TaskResponse> getDeletedTasks(String boardId, String actorId, Pageable pageable);
    List<TaskResponse> getPublicTasks(String boardId);
}
