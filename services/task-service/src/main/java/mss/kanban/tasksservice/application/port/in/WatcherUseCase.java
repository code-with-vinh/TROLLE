package mss.kanban.tasksservice.application.port.in;

import mss.kanban.tasksservice.dto.response.WatcherResponse;

import java.util.List;

public interface WatcherUseCase {
    WatcherResponse watchTask(String taskId, String userId);
    void unwatchTask(String taskId, String userId);
    List<WatcherResponse> getWatchers(String taskId, String actorId);
}
