package mss.kanban.tasksservice.application.port.out;

public interface BoardAccessPort {
    boolean canViewBoard(String userId, String boardId);

    boolean isBoardAdmin(String userId, String boardId);

    boolean isPublicBoard(String boardId);

    boolean isDoneColumn(String boardId, String columnId);
}
