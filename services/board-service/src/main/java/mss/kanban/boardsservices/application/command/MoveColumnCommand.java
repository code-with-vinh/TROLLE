package mss.kanban.boardsservices.application.command;

public record MoveColumnCommand(
        String previousColumnId,
        String nextColumnId
) {
}
