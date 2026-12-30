package mss.kanban.boardsservices.application.command;

import java.util.List;

public record CreateBoardCommand(
        String title,
        String description,
        String visibility,
        String backgroundType,
        String backgroundValue,
        List<String> seedColumns
) {
}
