package mss.kanban.tasksservice.application.port.out;

public interface TaskEventPublisherPort {
    void publishTaskCreated(Object event);
    void publishTaskMoved(Object event);
    void publishTaskAssigned(Object event);
    void publishTaskMentioned(Object event);
}
