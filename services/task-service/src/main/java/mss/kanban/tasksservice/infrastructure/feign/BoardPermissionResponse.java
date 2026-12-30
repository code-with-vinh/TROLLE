package mss.kanban.tasksservice.infrastructure.feign;

public record BoardPermissionResponse(
    String boardId,
    String userId,
    String role,
    boolean allowed
) {}
