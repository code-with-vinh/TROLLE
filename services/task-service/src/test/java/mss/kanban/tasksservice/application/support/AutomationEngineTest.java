package mss.kanban.tasksservice.application.support;

import mss.kanban.tasksservice.application.port.out.BoardAccessPort;
import mss.kanban.tasksservice.domain.aggregate.Task;
import mss.kanban.tasksservice.domain.entity.AutomationRule;
import mss.kanban.tasksservice.domain.entity.TaskChecklist;
import mss.kanban.tasksservice.domain.repository.AutomationRuleRepository;
import mss.kanban.tasksservice.domain.repository.TaskChecklistRepository;
import mss.kanban.tasksservice.domain.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AutomationEngineTest {

    @Mock
    private AutomationRuleRepository ruleRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskChecklistRepository checklistRepository;

    @Mock
    private BoardAccessPort boardAccessPort;

    @InjectMocks
    private AutomationEngine engine;

    @Test
    void whenTaskCreated_andRuleActive_shouldAssignToCreator() {
        // Arrange
        Task task = Task.create("board-1", "col-1", "Task Title", null, "MEDIUM",
                null, null, null, null, null, "creator-1",
                null, false, null, "0|a:");

        AutomationRule rule = new AutomationRule();
        rule.setBoardId("board-1");
        rule.setName("Assign to Creator Rule");
        rule.setTriggerType("TASK_CREATED");
        rule.setActionType("ASSIGN_TO_CREATOR");
        rule.setActive(true);

        when(ruleRepository.findByBoardIdAndTriggerTypeAndActiveIsTrue("board-1", "TASK_CREATED"))
                .thenReturn(List.of(rule));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Task result = engine.onTaskCreated(task);

        // Assert
        assertThat(result.getAssigneeId()).isEqualTo("creator-1");
        verify(taskRepository, times(1)).save(task);
    }

    @Test
    void whenTaskMovedToDone_andRuleActive_shouldCompleteChecklist() {
        // Arrange
        Task task = Task.create("board-1", "col-1", "Task Title", null, "MEDIUM",
                null, null, null, null, null, "creator-1",
                null, false, null, "0|a:");
        task.setId("task-123");

        AutomationRule rule = new AutomationRule();
        rule.setBoardId("board-1");
        rule.setName("Complete Checklist Rule");
        rule.setTriggerType("TASK_MOVED_TO_DONE");
        rule.setActionType("COMPLETE_CHECKLIST");
        rule.setActive(true);

        TaskChecklist item = new TaskChecklist();
        item.setTaskId("task-123");
        item.setDone(false);

        when(ruleRepository.findByBoardIdAndTriggerTypeAndActiveIsTrue("board-1", "TASK_MOVED_TO_DONE"))
                .thenReturn(List.of(rule));
        when(boardAccessPort.isDoneColumn("board-1", "col-done")).thenReturn(true);
        when(checklistRepository.findByTaskIdOrderByPositionAsc("task-123")).thenReturn(List.of(item));

        // Act
        engine.onTaskMoved(task, "col-done");

        // Assert
        assertThat(item.isDone()).isTrue();
        verify(checklistRepository, times(1)).save(item);
    }
}
