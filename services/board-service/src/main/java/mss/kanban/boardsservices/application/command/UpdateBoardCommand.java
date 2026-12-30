package mss.kanban.boardsservices.application.command;

public record UpdateBoardCommand(
        String title,
        String description,
        String visibility,
        String backgroundType,
        String backgroundValue
) {
}
