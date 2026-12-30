package mss.kanban.boardsservices.application.usecase;

import mss.kanban.boardsservices.application.command.CreateColumnCommand;
import mss.kanban.boardsservices.application.command.MoveColumnCommand;
import mss.kanban.boardsservices.application.command.UpdateColumnCommand;
import mss.kanban.boardsservices.application.dto.ColumnResult;

import java.util.List;

public interface ColumnUseCase {

    ColumnResult createColumn(String currentUserId, String boardId, CreateColumnCommand command);

    ColumnResult updateColumn(String currentUserId, String boardId, String columnId, UpdateColumnCommand command);

    ColumnResult moveColumn(String currentUserId, String boardId, String columnId, MoveColumnCommand command);

    void deleteColumn(String currentUserId, String boardId, String columnId);

    List<ColumnResult> getColumns(String currentUserId, String boardId);
}
