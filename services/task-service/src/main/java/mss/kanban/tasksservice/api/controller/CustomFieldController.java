package mss.kanban.tasksservice.api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mss.kanban.common.dto.ApiResponse;
import mss.kanban.tasksservice.application.port.in.CustomFieldUseCase;
import mss.kanban.tasksservice.dto.request.CreateCustomFieldRequest;
import mss.kanban.tasksservice.dto.request.ReorderCustomFieldsRequest;
import mss.kanban.tasksservice.dto.request.SetCustomFieldValueRequest;
import mss.kanban.tasksservice.dto.request.UpdateCustomFieldRequest;
import mss.kanban.tasksservice.dto.response.CustomFieldResponse;
import mss.kanban.tasksservice.dto.response.TaskCustomFieldValueResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
public class CustomFieldController {

    private final CustomFieldUseCase customFieldUseCase;

    // ── Field definitions (per board) ──

    @GetMapping("/custom-fields")
    public ResponseEntity<ApiResponse<List<CustomFieldResponse>>> getFields(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam String boardId) {
        return ResponseEntity.ok(ApiResponse.success(customFieldUseCase.getFields(boardId, userId)));
    }

    @PostMapping("/custom-fields")
    public ResponseEntity<ApiResponse<CustomFieldResponse>> createField(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody CreateCustomFieldRequest request) {
        return ResponseEntity.status(201).body(ApiResponse.created(customFieldUseCase.createField(request, userId)));
    }

    @PutMapping("/custom-fields/reorder")
    public ResponseEntity<ApiResponse<List<CustomFieldResponse>>> reorderFields(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody ReorderCustomFieldsRequest request) {
        return ResponseEntity.ok(ApiResponse.success(customFieldUseCase.reorderFields(request, userId)));
    }

    @PutMapping("/custom-fields/{fieldId}")
    public ResponseEntity<ApiResponse<CustomFieldResponse>> updateField(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String fieldId,
            @Valid @RequestBody UpdateCustomFieldRequest request) {
        return ResponseEntity.ok(ApiResponse.success(customFieldUseCase.updateField(fieldId, request, userId)));
    }

    @DeleteMapping("/custom-fields/{fieldId}")
    public ResponseEntity<ApiResponse<Void>> deleteField(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String fieldId) {
        customFieldUseCase.deleteField(fieldId, userId);
        return ResponseEntity.ok(ApiResponse.success("Custom field deleted successfully.", null));
    }

    // ── Field values (per task) ──

    @GetMapping("/{taskId}/custom-fields")
    public ResponseEntity<ApiResponse<List<TaskCustomFieldValueResponse>>> getTaskFieldValues(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String taskId) {
        return ResponseEntity.ok(ApiResponse.success(customFieldUseCase.getTaskFieldValues(taskId, userId)));
    }

    @PutMapping("/{taskId}/custom-fields/{fieldId}")
    public ResponseEntity<ApiResponse<TaskCustomFieldValueResponse>> setTaskFieldValue(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String taskId,
            @PathVariable String fieldId,
            @RequestBody SetCustomFieldValueRequest request) {
        return ResponseEntity.ok(ApiResponse.success(customFieldUseCase.setTaskFieldValue(taskId, fieldId, request, userId)));
    }
}
