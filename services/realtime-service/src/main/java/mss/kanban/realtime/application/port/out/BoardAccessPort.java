package mss.kanban.realtime.application.port.out;

public interface BoardAccessPort {

    boolean canViewBoard(String userId, String boardId);
}
