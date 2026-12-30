package mss.kanban.tasksservice.domain.repository;

import mss.kanban.tasksservice.domain.aggregate.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface TaskRepository {

    Task save(Task task);

    /** Day cac thay doi dang cho xuong DB - can khi danh so lai position theo nhieu buoc. */
    void flush();

    List<Task> findByBoardIdAndDeletedAtIsNullOrderByColumnIdAscPositionAsc(String boardId);

    Page<Task> findDeletedByBoardId(String boardId, Pageable pageable);

    List<Task> findByColumnIdAndDeletedAtIsNullOrderByPositionAsc(String columnId);

    Optional<Task> findById(String id);

    Optional<Task> findByIdAndDeletedAtIsNull(String id);

    long countByColumnIdAndDeletedAtIsNull(String columnId);

    String findMaxPositionByColumnId(String columnId);

    Page<Task> search(String boardId, String keyword, String assigneeId, String priority, String labelId,
                      OffsetDateTime dueFrom, OffsetDateTime dueTo, Boolean blocked, Pageable pageable);
}
