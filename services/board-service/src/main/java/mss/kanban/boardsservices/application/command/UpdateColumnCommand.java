package mss.kanban.boardsservices.application.command;

public record UpdateColumnCommand(
        String title,
        String color,
        Integer wipLimit,
        Boolean isDoneColumn
) {
}
