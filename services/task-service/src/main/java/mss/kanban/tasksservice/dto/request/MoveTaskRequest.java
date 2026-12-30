package mss.kanban.tasksservice.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Chuyen task sang cot khac. Neu gui kem previousTaskId/nextTaskId thi task se duoc
 * chen dung khe do trong cot dich; khong gui gi thi mac dinh xuong cuoi cot.
 */
public record MoveTaskRequest(
        @NotBlank String columnId,
        String position,
        String previousTaskId,
        String nextTaskId
) {
}
