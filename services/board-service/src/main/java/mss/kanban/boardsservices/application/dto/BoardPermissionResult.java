package mss.kanban.boardsservices.application.dto;

public record BoardPermissionResult(
        String boardId,
        String userId,
        String role,
        boolean allowed
) {
    public boolean isMember() {
        return allowed;
    }
}
