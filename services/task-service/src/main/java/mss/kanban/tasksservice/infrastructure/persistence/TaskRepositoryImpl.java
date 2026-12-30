package mss.kanban.tasksservice.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.tasksservice.domain.aggregate.Task;
import mss.kanban.tasksservice.domain.repository.TaskRepository;
import mss.kanban.tasksservice.infrastructure.persistence.entity.TaskJpaEntity;
import mss.kanban.tasksservice.infrastructure.persistence.entity.TaskLabelJpaEntity;
import mss.kanban.tasksservice.infrastructure.persistence.repository.SpringDataTaskRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class TaskRepositoryImpl implements TaskRepository {

    private final SpringDataTaskRepository delegate;
    private final TaskPersistenceMapper mapper;

    @Override
    public Task save(Task task) {
        return mapper.toDomain(delegate.save(mapper.toJpa(task)));
    }

    @Override
    public void flush() {
        delegate.flush();
    }

    @Override
    public List<Task> findByBoardIdAndDeletedAtIsNullOrderByColumnIdAscPositionAsc(String boardId) {
        return delegate.findByBoardIdAndDeletedAtIsNullOrderByColumnIdAscPositionAsc(boardId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Page<Task> findDeletedByBoardId(String boardId, Pageable pageable) {
        return delegate.findByBoardIdAndDeletedAtIsNotNullOrderByDeletedAtDesc(boardId, pageable).map(mapper::toDomain);
    }

    @Override
    public List<Task> findByColumnIdAndDeletedAtIsNullOrderByPositionAsc(String columnId) {
        return delegate.findByColumnIdAndDeletedAtIsNullOrderByPositionAsc(columnId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Task> findById(String id) {
        return delegate.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Task> findByIdAndDeletedAtIsNull(String id) {
        return delegate.findByIdAndDeletedAtIsNull(id).map(mapper::toDomain);
    }

    @Override
    public long countByColumnIdAndDeletedAtIsNull(String columnId) {
        return delegate.countByColumnIdAndDeletedAtIsNull(columnId);
    }

    @Override
    public String findMaxPositionByColumnId(String columnId) {
        return delegate.findMaxPositionByColumnId(columnId);
    }

    @Override
    public Page<Task> search(String boardId, String keyword, String assigneeId, String priority, String labelId,
                             OffsetDateTime dueFrom, OffsetDateTime dueTo, Boolean blocked, Pageable pageable) {
        Specification<TaskJpaEntity> spec = (root, query, cb) -> cb.and(
                cb.equal(root.get("boardId"), boardId),
                cb.isNull(root.get("deletedAt"))
        );
        if (StringUtils.hasText(keyword)) {
            String likeKeyword = "%" + keyword.toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("title")), likeKeyword),
                    cb.like(cb.lower(root.get("description")), likeKeyword)
            ));
        }
        if (StringUtils.hasText(assigneeId)) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("assigneeId"), assigneeId));
        }
        if (StringUtils.hasText(priority)) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("priority"), priority));
        }
        if (dueFrom != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("dueDate"), dueFrom));
        }
        if (dueTo != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("dueDate"), dueTo));
        }
        if (blocked != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("blocked"), blocked));
        }
        if (StringUtils.hasText(labelId)) {
            spec = spec.and((root, query, cb) -> {
                var subquery = query.subquery(String.class);
                var taskLabel = subquery.from(TaskLabelJpaEntity.class);
                subquery.select(taskLabel.get("id").get("taskId"))
                        .where(
                                cb.equal(taskLabel.get("id").get("taskId"), root.get("id")),
                                cb.equal(taskLabel.get("id").get("labelId"), labelId)
                        );
                return cb.exists(subquery);
            });
        }
        return delegate.findAll(spec, pageable).map(mapper::toDomain);
    }
}
