package mss.kanban.tasksservice.api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mss.kanban.common.dto.ApiResponse;
import mss.kanban.tasksservice.dto.request.AssignTaskRequest;
import mss.kanban.tasksservice.dto.request.CreateAttachmentRequest;
import mss.kanban.tasksservice.dto.request.CreateChecklistRequest;
import mss.kanban.tasksservice.dto.request.CreateCommentRequest;
import mss.kanban.tasksservice.dto.request.CreateLabelRequest;
import mss.kanban.tasksservice.dto.request.CreateTaskRequest;
import mss.kanban.tasksservice.dto.request.MoveTaskRequest;
import mss.kanban.tasksservice.dto.request.ReorderChecklistRequest;
import mss.kanban.tasksservice.dto.request.ReorderTaskRequest;
import mss.kanban.tasksservice.dto.request.UpdateChecklistRequest;
import mss.kanban.tasksservice.dto.request.UpdateCommentRequest;
import mss.kanban.tasksservice.dto.request.UpdateLabelRequest;
import mss.kanban.tasksservice.dto.request.UpdateTaskRequest;
import mss.kanban.tasksservice.dto.response.ActivityResponse;
import mss.kanban.tasksservice.dto.response.AttachmentResponse;
import mss.kanban.tasksservice.dto.response.BoardAnalyticsResponse;
import mss.kanban.tasksservice.dto.response.ChecklistResponse;
import mss.kanban.tasksservice.dto.response.CommentResponse;
import mss.kanban.tasksservice.dto.response.LabelResponse;
import mss.kanban.tasksservice.dto.response.TaskResponse;
import mss.kanban.tasksservice.dto.response.WatcherResponse;
import mss.kanban.tasksservice.application.port.in.ActivityQueryUseCase;
import mss.kanban.tasksservice.application.port.in.AnalyticsUseCase;
import mss.kanban.tasksservice.application.port.in.AttachmentUseCase;
import mss.kanban.tasksservice.application.port.in.ChecklistUseCase;
import mss.kanban.tasksservice.application.port.in.CommentUseCase;
import mss.kanban.tasksservice.application.port.in.LabelUseCase;
import mss.kanban.tasksservice.application.port.in.TaskCrudUseCase;
import mss.kanban.tasksservice.application.port.in.WatcherUseCase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskCrudUseCase taskCrudUseCase;
    private final LabelUseCase labelUseCase;
    private final CommentUseCase commentUseCase;
    private final AttachmentUseCase attachmentUseCase;
    private final ChecklistUseCase checklistUseCase;
    private final WatcherUseCase watcherUseCase;
    private final ActivityQueryUseCase activityQueryUseCase;
    private final AnalyticsUseCase analyticsUseCase;

    @PostMapping
    public ResponseEntity<ApiResponse<TaskResponse>> createTask(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader(value = "X-User-Name", required = false) String userName,
            @Valid @RequestBody CreateTaskRequest request) {
        return ResponseEntity.status(201).body(ApiResponse.created(taskCrudUseCase.createTask(request, userId, actorName(userName, userId))));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getTasks(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam(required = false) String boardId,
            @RequestParam(required = false) String columnId) {
        return ResponseEntity.ok(ApiResponse.success(taskCrudUseCase.getTasks(boardId, columnId, userId)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<TaskResponse>>> searchTasks(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam String boardId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String assigneeId,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String labelId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime dueFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime dueTo,
            @RequestParam(required = false) Boolean isBlocked,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(taskCrudUseCase.searchTasks(
                boardId, keyword, assigneeId, priority, labelId, dueFrom, dueTo, isBlocked, userId, pageable
        )));
    }

    @GetMapping("/trash")
    public ResponseEntity<ApiResponse<Page<TaskResponse>>> getDeletedTasks(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam String boardId,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(taskCrudUseCase.getDeletedTasks(boardId, userId, pageable)));
    }

    @GetMapping("/analytics")
    public ResponseEntity<ApiResponse<BoardAnalyticsResponse>> getBoardAnalytics(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam String boardId) {
        return ResponseEntity.ok(ApiResponse.success(analyticsUseCase.getBoardAnalytics(boardId, userId)));
    }

    @GetMapping("/activities")
    public ResponseEntity<ApiResponse<Page<ActivityResponse>>> getBoardActivities(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam String boardId,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(activityQueryUseCase.getBoardActivities(boardId, userId, pageable)));
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<ApiResponse<TaskResponse>> getTask(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String taskId) {
        return ResponseEntity.ok(ApiResponse.success(taskCrudUseCase.getTask(taskId, userId)));
    }

    @PatchMapping("/{taskId}")
    public ResponseEntity<ApiResponse<TaskResponse>> updateTask(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader(value = "X-User-Name", required = false) String userName,
            @PathVariable String taskId,
            @Valid @RequestBody UpdateTaskRequest request) {
        return ResponseEntity.ok(ApiResponse.success(taskCrudUseCase.updateTask(taskId, request, userId, actorName(userName, userId))));
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<ApiResponse<Void>> deleteTask(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader(value = "X-User-Name", required = false) String userName,
            @PathVariable String taskId) {
        taskCrudUseCase.deleteTask(taskId, userId, actorName(userName, userId));
        return ResponseEntity.ok(ApiResponse.success("Task deleted successfully.", null));
    }

    @PutMapping("/{taskId}/restore")
    public ResponseEntity<ApiResponse<TaskResponse>> restoreTask(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader(value = "X-User-Name", required = false) String userName,
            @PathVariable String taskId) {
        return ResponseEntity.ok(ApiResponse.success(taskCrudUseCase.restoreTask(taskId, userId, actorName(userName, userId))));
    }

    @PatchMapping("/{taskId}/move")
    public ResponseEntity<ApiResponse<TaskResponse>> moveTask(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader(value = "X-User-Name", required = false) String userName,
            @PathVariable String taskId,
            @Valid @RequestBody MoveTaskRequest request) {
        return ResponseEntity.ok(ApiResponse.success(taskCrudUseCase.moveTask(taskId, request, userId, actorName(userName, userId))));
    }

    @PatchMapping("/{taskId}/position")
    public ResponseEntity<ApiResponse<TaskResponse>> reorderTask(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader(value = "X-User-Name", required = false) String userName,
            @PathVariable String taskId,
            @Valid @RequestBody ReorderTaskRequest request) {
        return ResponseEntity.ok(ApiResponse.success(taskCrudUseCase.reorderTask(taskId, request, userId, actorName(userName, userId))));
    }

    @PatchMapping("/{taskId}/assign")
    public ResponseEntity<ApiResponse<TaskResponse>> assignTask(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader(value = "X-User-Name", required = false) String userName,
            @PathVariable String taskId,
            @Valid @RequestBody AssignTaskRequest request) {
        return ResponseEntity.ok(ApiResponse.success(taskCrudUseCase.assignTask(taskId, request, userId, actorName(userName, userId))));
    }

    @PatchMapping("/{taskId}/unassign")
    public ResponseEntity<ApiResponse<TaskResponse>> unassignTask(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader(value = "X-User-Name", required = false) String userName,
            @PathVariable String taskId) {
        return ResponseEntity.ok(ApiResponse.success(taskCrudUseCase.unassignTask(taskId, userId, actorName(userName, userId))));
    }

    @PostMapping("/labels")
    public ResponseEntity<ApiResponse<LabelResponse>> createLabel(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody CreateLabelRequest request) {
        return ResponseEntity.status(201).body(ApiResponse.created(labelUseCase.createLabel(request, userId)));
    }

    @GetMapping("/labels")
    public ResponseEntity<ApiResponse<List<LabelResponse>>> getLabels(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam String boardId) {
        return ResponseEntity.ok(ApiResponse.success(labelUseCase.getLabels(boardId, userId)));
    }

    @PutMapping("/labels/{labelId}")
    public ResponseEntity<ApiResponse<LabelResponse>> updateLabel(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String labelId,
            @Valid @RequestBody UpdateLabelRequest request) {
        return ResponseEntity.ok(ApiResponse.success(labelUseCase.updateLabel(labelId, request, userId)));
    }

    @DeleteMapping("/labels/{labelId}")
    public ResponseEntity<ApiResponse<Void>> deleteLabel(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String labelId) {
        labelUseCase.deleteLabel(labelId, userId);
        return ResponseEntity.ok(ApiResponse.success("Label deleted successfully.", null));
    }

    @PostMapping("/{taskId}/labels/{labelId}")
    public ResponseEntity<ApiResponse<TaskResponse>> addLabelToTask(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader(value = "X-User-Name", required = false) String userName,
            @PathVariable String taskId,
            @PathVariable String labelId) {
        return ResponseEntity.ok(ApiResponse.success(labelUseCase.addLabelToTask(taskId, labelId, userId, actorName(userName, userId))));
    }

    @DeleteMapping("/{taskId}/labels/{labelId}")
    public ResponseEntity<ApiResponse<TaskResponse>> removeLabelFromTask(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader(value = "X-User-Name", required = false) String userName,
            @PathVariable String taskId,
            @PathVariable String labelId) {
        return ResponseEntity.ok(ApiResponse.success(labelUseCase.removeLabelFromTask(taskId, labelId, userId, actorName(userName, userId))));
    }

    @PostMapping("/{taskId}/comments")
    public ResponseEntity<ApiResponse<CommentResponse>> createComment(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String taskId,
            @Valid @RequestBody CreateCommentRequest request) {
        return ResponseEntity.status(201).body(ApiResponse.created(commentUseCase.createComment(taskId, request, userId)));
    }

    @GetMapping("/{taskId}/comments")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getComments(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String taskId) {
        return ResponseEntity.ok(ApiResponse.success(commentUseCase.getComments(taskId, userId)));
    }

    @PutMapping("/{taskId}/comments/{commentId}")
    public ResponseEntity<ApiResponse<CommentResponse>> updateComment(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String taskId,
            @PathVariable String commentId,
            @Valid @RequestBody UpdateCommentRequest request) {
        return ResponseEntity.ok(ApiResponse.success(commentUseCase.updateComment(taskId, commentId, request, userId)));
    }

    @DeleteMapping("/{taskId}/comments/{commentId}")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String taskId,
            @PathVariable String commentId) {
        commentUseCase.deleteComment(taskId, commentId, userId);
        return ResponseEntity.ok(ApiResponse.success("Comment deleted successfully.", null));
    }

    @PostMapping("/{taskId}/attachments")
    public ResponseEntity<ApiResponse<AttachmentResponse>> createAttachment(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String taskId,
            @Valid @RequestBody CreateAttachmentRequest request) {
        return ResponseEntity.status(201).body(ApiResponse.created(attachmentUseCase.createAttachment(taskId, request, userId)));
    }

    @PostMapping(value = "/{taskId}/attachments/upload", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<AttachmentResponse>> uploadAttachment(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String taskId,
            @org.springframework.web.bind.annotation.RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        return ResponseEntity.status(201).body(ApiResponse.created(attachmentUseCase.uploadAttachment(taskId, file, userId)));
    }

    @GetMapping("/{taskId}/attachments")
    public ResponseEntity<ApiResponse<List<AttachmentResponse>>> getAttachments(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String taskId) {
        return ResponseEntity.ok(ApiResponse.success(attachmentUseCase.getAttachments(taskId, userId)));
    }

    @DeleteMapping("/{taskId}/attachments/{attachmentId}")
    public ResponseEntity<ApiResponse<Void>> deleteAttachment(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String taskId,
            @PathVariable String attachmentId) {
        attachmentUseCase.deleteAttachment(taskId, attachmentId, userId);
        return ResponseEntity.ok(ApiResponse.success("Attachment deleted successfully.", null));
    }

    @GetMapping("/{taskId}/checklists")
    public ResponseEntity<ApiResponse<List<ChecklistResponse>>> getChecklist(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String taskId) {
        return ResponseEntity.ok(ApiResponse.success(checklistUseCase.getChecklist(taskId, userId)));
    }

    @PostMapping("/{taskId}/checklists")
    public ResponseEntity<ApiResponse<ChecklistResponse>> createChecklist(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader(value = "X-User-Name", required = false) String userName,
            @PathVariable String taskId,
            @Valid @RequestBody CreateChecklistRequest request) {
        return ResponseEntity.status(201).body(ApiResponse.created(checklistUseCase.createChecklist(taskId, request, userId, actorName(userName, userId))));
    }

    @PutMapping("/{taskId}/checklists/{itemId}")
    public ResponseEntity<ApiResponse<ChecklistResponse>> updateChecklist(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader(value = "X-User-Name", required = false) String userName,
            @PathVariable String taskId,
            @PathVariable String itemId,
            @Valid @RequestBody UpdateChecklistRequest request) {
        return ResponseEntity.ok(ApiResponse.success(checklistUseCase.updateChecklist(taskId, itemId, request, userId, actorName(userName, userId))));
    }

    @DeleteMapping("/{taskId}/checklists/{itemId}")
    public ResponseEntity<ApiResponse<Void>> deleteChecklist(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader(value = "X-User-Name", required = false) String userName,
            @PathVariable String taskId,
            @PathVariable String itemId) {
        checklistUseCase.deleteChecklist(taskId, itemId, userId, actorName(userName, userId));
        return ResponseEntity.ok(ApiResponse.success("Checklist item deleted successfully.", null));
    }

    @PatchMapping("/{taskId}/checklists/{itemId}/position")
    public ResponseEntity<ApiResponse<ChecklistResponse>> reorderChecklist(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader(value = "X-User-Name", required = false) String userName,
            @PathVariable String taskId,
            @PathVariable String itemId,
            @Valid @RequestBody ReorderChecklistRequest request) {
        return ResponseEntity.ok(ApiResponse.success(checklistUseCase.reorderChecklist(taskId, itemId, request, userId, actorName(userName, userId))));
    }

    @PostMapping("/{taskId}/watch")
    public ResponseEntity<ApiResponse<WatcherResponse>> watchTask(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String taskId) {
        return ResponseEntity.status(201).body(ApiResponse.created(watcherUseCase.watchTask(taskId, userId)));
    }

    @DeleteMapping("/{taskId}/watch")
    public ResponseEntity<ApiResponse<Void>> unwatchTask(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String taskId) {
        watcherUseCase.unwatchTask(taskId, userId);
        return ResponseEntity.ok(ApiResponse.success("Task unwatched successfully.", null));
    }

    @GetMapping("/{taskId}/watchers")
    public ResponseEntity<ApiResponse<List<WatcherResponse>>> getWatchers(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String taskId) {
        return ResponseEntity.ok(ApiResponse.success(watcherUseCase.getWatchers(taskId, userId)));
    }

    @GetMapping("/{taskId}/activities")
    public ResponseEntity<ApiResponse<Page<ActivityResponse>>> getTaskActivities(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String taskId,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(activityQueryUseCase.getTaskActivities(taskId, userId, pageable)));
    }

    private String actorName(String userName, String userId) {
        return userName == null || userName.isBlank() ? userId : userName;
    }
}
