package mss.kanban.realtime.application.usecase;

public interface BoardSubscriptionUseCase {

    boolean canSubscribeToBoard(String userId, String boardId);
}
