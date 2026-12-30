package mss.kanban.boardsservices.application.command;

public record CreateColumnCommand(
        String title,
        String color,
        Integer wipLimit,
        Boolean isDoneColumn
) {
}
