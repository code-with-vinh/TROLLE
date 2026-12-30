package mss.kanban.tasksservice.application.usecase;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import mss.kanban.tasksservice.application.port.in.WatcherUseCase;
import mss.kanban.tasksservice.application.support.TaskAccessGuard;
import mss.kanban.tasksservice.domain.entity.TaskWatcher;
import mss.kanban.tasksservice.domain.repository.TaskWatcherRepository;
import mss.kanban.tasksservice.domain.vo.TaskWatcherId;
import mss.kanban.tasksservice.dto.response.WatcherResponse;
import mss.kanban.tasksservice.mapper.TaskMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WatcherUseCaseService implements WatcherUseCase {

    private final TaskWatcherRepository watcherRepository;
    private final TaskAccessGuard accessGuard;
    private final TaskMapper mapper;

    @Override
    @Transactional
    public WatcherResponse watchTask(String taskId, String userId) {
        accessGuard.findAccessibleTask(taskId, userId);
        TaskWatcherId id = new TaskWatcherId();
        id.setTaskId(taskId);
        id.setUserId(userId);
        TaskWatcher watcher = watcherRepository.findById(id).orElseGet(() -> {
            TaskWatcher newWatcher = new TaskWatcher();
            newWatcher.setId(id);
            return watcherRepository.save(newWatcher);
        });
        return mapper.toWatcherResponse(watcher);
    }

    @Override
    @Transactional
    public void unwatchTask(String taskId, String userId) {
        accessGuard.findAccessibleTask(taskId, userId);
        TaskWatcherId id = new TaskWatcherId();
        id.setTaskId(taskId);
        id.setUserId(userId);
        watcherRepository.deleteById(id);
    }

    @Override
    public List<WatcherResponse> getWatchers(String taskId, String actorId) {
        accessGuard.findAccessibleTask(taskId, actorId);
        return watcherRepository.findByIdTaskId(taskId).stream()
                .map(mapper::toWatcherResponse)
                .toList();
    }
}
