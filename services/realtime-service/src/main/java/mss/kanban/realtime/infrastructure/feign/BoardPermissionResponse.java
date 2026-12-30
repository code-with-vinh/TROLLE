package mss.kanban.realtime.infrastructure.feign;

public record BoardPermissionResponse(
    String boardId,
    String userId,
    String role,
    boolean allowed
) {}
