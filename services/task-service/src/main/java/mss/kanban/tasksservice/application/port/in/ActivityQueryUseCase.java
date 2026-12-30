package mss.kanban.tasksservice.application.port.in;

import mss.kanban.tasksservice.dto.response.ActivityResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ActivityQueryUseCase {
    Page<ActivityResponse> getTaskActivities(String taskId, String actorId, Pageable pageable);
    Page<ActivityResponse> getBoardActivities(String boardId, String actorId, Pageable pageable);
}
