package mss.kanban.tasksservice.domain.repository;

import mss.kanban.tasksservice.domain.entity.TaskActivityLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TaskActivityLogRepository {

    TaskActivityLog save(TaskActivityLog activity);

    Page<TaskActivityLog> findByTaskIdOrderByOccurredAtDesc(String taskId, Pageable pageable);

    Page<TaskActivityLog> findByBoardIdOrderByOccurredAtDesc(String boardId, Pageable pageable);
}
