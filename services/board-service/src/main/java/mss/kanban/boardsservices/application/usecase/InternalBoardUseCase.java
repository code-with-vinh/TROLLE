package mss.kanban.boardsservices.application.usecase;

import mss.kanban.boardsservices.application.dto.BoardPermissionResult;
import mss.kanban.boardsservices.application.dto.PublicBoardResult;

public interface InternalBoardUseCase {
    BoardPermissionResult checkPermission(String boardId, String userId);

    boolean isPublicBoard(String boardId);

    boolean isDoneColumn(String boardId, String columnId);

    PublicBoardResult getPublicBoard(String boardId);
}
