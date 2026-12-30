package mss.kanban.tasksservice.application.support;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mss.kanban.tasksservice.application.port.out.BoardAccessPort;
import mss.kanban.tasksservice.domain.aggregate.Task;
import mss.kanban.tasksservice.domain.entity.AutomationRule;
import mss.kanban.tasksservice.domain.entity.TaskChecklist;
import mss.kanban.tasksservice.domain.repository.AutomationRuleRepository;
import mss.kanban.tasksservice.domain.repository.TaskChecklistRepository;
import mss.kanban.tasksservice.domain.repository.TaskRepository;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Runs board automation rules synchronously inside the task use-case transaction.
 * Triggers: TASK_CREATED, TASK_MOVED_TO_DONE. Actions: ASSIGN_TO_CREATOR, COMPLETE_CHECKLIST.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AutomationEngine {

    private static final String TRIGGER_CREATED = "TASK_CREATED";
    private static final String TRIGGER_MOVED_TO_DONE = "TASK_MOVED_TO_DONE";
    private static final String ACTION_ASSIGN_TO_CREATOR = "ASSIGN_TO_CREATOR";
    private static final String ACTION_COMPLETE_CHECKLIST = "COMPLETE_CHECKLIST";

    private final AutomationRuleRepository ruleRepository;
    private final TaskRepository taskRepository;
    private final TaskChecklistRepository checklistRepository;
    private final BoardAccessPort boardAccessPort;

    /** Applies TASK_CREATED rules; returns the (possibly re-saved) task. */
    public Task onTaskCreated(Task task) {
        Task current = task;
        for (AutomationRule rule : activeRules(task.getBoardId(), TRIGGER_CREATED)) {
            if (ACTION_ASSIGN_TO_CREATOR.equals(rule.getActionType())
                    && !StringUtils.hasText(current.getAssigneeId())
                    && StringUtils.hasText(current.getCreatedBy())) {
                current.assignTo(current.getCreatedBy());
                current = taskRepository.save(current);
                log.debug("Automation '{}' assigned task {} to creator {}", rule.getName(), current.getId(), current.getCreatedBy());
            }
        }
        return current;
    }

    /** Applies TASK_MOVED_TO_DONE rules when the target column is a done column. */
    public void onTaskMoved(Task task, String targetColumnId) {
        List<AutomationRule> rules = activeRules(task.getBoardId(), TRIGGER_MOVED_TO_DONE);
        if (rules.isEmpty() || !boardAccessPort.isDoneColumn(task.getBoardId(), targetColumnId)) {
            return;
        }
        for (AutomationRule rule : rules) {
            if (ACTION_COMPLETE_CHECKLIST.equals(rule.getActionType())) {
                completeChecklist(task.getId());
                log.debug("Automation '{}' completed checklist for task {}", rule.getName(), task.getId());
            }
        }
    }

    private void completeChecklist(String taskId) {
        for (TaskChecklist item : checklistRepository.findByTaskIdOrderByPositionAsc(taskId)) {
            if (!item.isDone()) {
                item.setDone(true);
                checklistRepository.save(item);
            }
        }
    }

    private List<AutomationRule> activeRules(String boardId, String triggerType) {
        return ruleRepository.findByBoardIdAndTriggerTypeAndActiveIsTrue(boardId, triggerType);
    }
}
