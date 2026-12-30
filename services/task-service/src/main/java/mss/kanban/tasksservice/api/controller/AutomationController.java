package mss.kanban.tasksservice.api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mss.kanban.common.dto.ApiResponse;
import mss.kanban.tasksservice.application.port.in.AutomationUseCase;
import mss.kanban.tasksservice.dto.request.CreateAutomationRuleRequest;
import mss.kanban.tasksservice.dto.request.UpdateAutomationRuleRequest;
import mss.kanban.tasksservice.dto.response.AutomationRuleResponse;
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
@RequestMapping("/api/v1/tasks/automations")
@RequiredArgsConstructor
public class AutomationController {

    private final AutomationUseCase automationUseCase;

    @GetMapping
    public ResponseEntity<ApiResponse<List<AutomationRuleResponse>>> getRules(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam String boardId) {
        return ResponseEntity.ok(ApiResponse.success(automationUseCase.getRules(boardId, userId)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AutomationRuleResponse>> createRule(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody CreateAutomationRuleRequest request) {
        return ResponseEntity.status(201).body(ApiResponse.created(automationUseCase.createRule(request, userId)));
    }

    @PutMapping("/{ruleId}")
    public ResponseEntity<ApiResponse<AutomationRuleResponse>> updateRule(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String ruleId,
            @Valid @RequestBody UpdateAutomationRuleRequest request) {
        return ResponseEntity.ok(ApiResponse.success(automationUseCase.updateRule(ruleId, request, userId)));
    }

    @DeleteMapping("/{ruleId}")
    public ResponseEntity<ApiResponse<Void>> deleteRule(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String ruleId) {
        automationUseCase.deleteRule(ruleId, userId);
        return ResponseEntity.ok(ApiResponse.success("Automation rule deleted successfully.", null));
    }
}
