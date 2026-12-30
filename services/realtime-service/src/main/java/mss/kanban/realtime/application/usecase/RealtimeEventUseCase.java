package mss.kanban.realtime.application.usecase;

import mss.kanban.event.task.TaskAssignedEvent;
import mss.kanban.event.task.TaskCreatedEvent;
import mss.kanban.event.task.TaskMentionedEvent;
import mss.kanban.event.task.TaskMovedEvent;

public interface RealtimeEventUseCase {

    void publishTaskCreated(TaskCreatedEvent event);

    void publishTaskMoved(TaskMovedEvent event);

    void publishTaskAssigned(TaskAssignedEvent event);

    void publishTaskMentioned(TaskMentionedEvent event);

    void publishBoardUpdated(mss.kanban.event.board.BoardUpdatedEvent event);
}
