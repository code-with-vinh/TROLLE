package mss.kanban.tasksservice.application.port.in;

import mss.kanban.tasksservice.dto.response.BoardAnalyticsResponse;

public interface AnalyticsUseCase {
    BoardAnalyticsResponse getBoardAnalytics(String boardId, String actorId);
}
