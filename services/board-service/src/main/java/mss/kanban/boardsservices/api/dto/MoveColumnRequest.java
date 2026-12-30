package mss.kanban.boardsservices.api.dto;

public record MoveColumnRequest(
        String previousColumnId,
        String nextColumnId
) {
}
