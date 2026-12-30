package mss.kanban.tasksservice.application.support;

import lombok.RequiredArgsConstructor;
import mss.kanban.tasksservice.domain.aggregate.Task;
import mss.kanban.tasksservice.domain.entity.TaskActivityLog;
import mss.kanban.tasksservice.domain.entity.TaskChecklist;
import mss.kanban.tasksservice.domain.repository.TaskActivityLogRepository;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Writes task activity-log entries and builds field snapshots for audit history.
 */
@Component
@RequiredArgsConstructor
public class TaskActivityLogger {

    private final TaskActivityLogRepository activityRepository;

    public void log(Task task, String actorId, String actorName, String action,
                    Map<String, Object> oldValue, Map<String, Object> newValue) {
        TaskActivityLog activity = new TaskActivityLog();
        activity.setTaskId(task.getId());
        activity.setBoardId(task.getBoardId());
        activity.setActorId(actorId);
        activity.setActorName(TaskTextUtils.defaultText(actorName, actorId));
        activity.setAction(action);
        activity.setOldValue(oldValue);
        activity.setNewValue(newValue);
        activityRepository.save(activity);
    }

    public Map<String, Object> snapshot(Task task) {
        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("id", task.getId());
        snapshot.put("boardId", task.getBoardId());
        snapshot.put("columnId", task.getColumnId());
        snapshot.put("title", task.getTitle());
        snapshot.put("description", task.getDescription());
        snapshot.put("position", task.getPosition());
        snapshot.put("priority", task.getPriority());
        snapshot.put("assigneeId", task.getAssigneeId());
        snapshot.put("storyPoints", task.getStoryPoints());
        snapshot.put("blocked", task.isBlocked());
        snapshot.put("blockedReason", task.getBlockedReason());
        snapshot.put("deletedAt", task.getDeletedAt());
        return snapshot;
    }

    public Map<String, Object> checklistSnapshot(TaskChecklist checklist) {
        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("id", checklist.getId());
        snapshot.put("title", checklist.getTitle());
        snapshot.put("done", checklist.isDone());
        snapshot.put("position", checklist.getPosition());
        snapshot.put("assigneeId", checklist.getAssigneeId());
        snapshot.put("dueDate", checklist.getDueDate());
        return snapshot;
    }
}
