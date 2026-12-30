package mss.kanban.tasksservice.application.usecase;

import lombok.RequiredArgsConstructor;
import mss.kanban.tasksservice.application.port.in.ActivityQueryUseCase;
import mss.kanban.tasksservice.application.support.TaskAccessGuard;
import mss.kanban.tasksservice.domain.repository.TaskActivityLogRepository;
import mss.kanban.tasksservice.dto.response.ActivityResponse;
import mss.kanban.tasksservice.mapper.TaskMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ActivityQueryUseCaseService implements ActivityQueryUseCase {

    private final TaskActivityLogRepository activityRepository;
    private final TaskAccessGuard accessGuard;
    private final TaskMapper mapper;

    @Override
    public Page<ActivityResponse> getTaskActivities(String taskId, String actorId, Pageable pageable) {
        accessGuard.findAccessibleTask(taskId, actorId);
        return activityRepository.findByTaskIdOrderByOccurredAtDesc(taskId, pageable).map(mapper::toActivityResponse);
    }

    @Override
    public Page<ActivityResponse> getBoardActivities(String boardId, String actorId, Pageable pageable) {
        // Board-wide activity log is restricted to owners/admins.
        accessGuard.ensureBoardAdmin(actorId, boardId);
        return activityRepository.findByBoardIdOrderByOccurredAtDesc(boardId, pageable).map(mapper::toActivityResponse);
    }
}
