package mss.kanban.event;

import mss.kanban.event.task.TaskAssignedEvent;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class CommonEventTests {

    @Test
    void taskAssignedEventBuildsCorrectly() {
        TaskAssignedEvent event = TaskAssignedEvent.builder()
                .taskId("task-001")
                .boardId("board-001")
                .assigneeId("user-001")
                .occurredAt(LocalDateTime.now())
                .build();

        assertEquals("task-001", event.getTaskId());
        assertNotNull(event.getOccurredAt());
    }
}
