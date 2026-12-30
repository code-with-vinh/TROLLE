package mss.kanban.boardsservices.application.dto;

import java.util.List;

/** A public (unauthenticated) view of a board: basic board info + its columns. */
public record PublicBoardResult(
        BoardResult board,
        List<ColumnResult> columns
) {
}
