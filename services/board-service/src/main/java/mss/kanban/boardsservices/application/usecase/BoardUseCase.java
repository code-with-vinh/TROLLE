package mss.kanban.boardsservices.application.usecase;

import mss.kanban.boardsservices.application.command.CreateBoardCommand;
import mss.kanban.boardsservices.application.command.JoinBoardCommand;
import mss.kanban.boardsservices.application.command.TransferOwnershipCommand;
import mss.kanban.boardsservices.application.command.UpdateBoardCommand;
import mss.kanban.boardsservices.application.dto.BoardResult;

import java.util.List;

public interface BoardUseCase {

    BoardResult createBoard(String currentUserId, CreateBoardCommand command);

    List<BoardResult> getMyBoards(String currentUserId);

    BoardResult getBoard(String currentUserId, String boardId);

    BoardResult updateBoard(String currentUserId, String boardId, UpdateBoardCommand command);

    String archiveBoard(String currentUserId, String boardId);

    String unarchiveBoard(String currentUserId, String boardId);

    void deleteBoard(String currentUserId, String boardId);

    BoardResult joinByCode(String currentUserId, JoinBoardCommand command);

    BoardResult regenerateCode(String currentUserId, String boardId);

    String transferOwnership(String currentUserId, String boardId, TransferOwnershipCommand command);

    BoardResult setFavorite(String currentUserId, String boardId, boolean favorite);
}
