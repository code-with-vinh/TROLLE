package mss.kanban.boardsservices.api.dto;

public record BoardPermissionResponse(
        String boardId,
        String userId,
        String role,
        boolean allowed
) {
    public boolean isMember() {
        return allowed;
    }
}
