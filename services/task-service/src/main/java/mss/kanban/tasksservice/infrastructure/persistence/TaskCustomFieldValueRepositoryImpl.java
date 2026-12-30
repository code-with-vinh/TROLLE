package mss.kanban.tasksservice.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.tasksservice.domain.entity.TaskCustomFieldValue;
import mss.kanban.tasksservice.domain.repository.TaskCustomFieldValueRepository;
import mss.kanban.tasksservice.infrastructure.persistence.entity.TaskCustomFieldValueJpaEntity;
import mss.kanban.tasksservice.infrastructure.persistence.entity.TaskCustomFieldValueJpaId;
import mss.kanban.tasksservice.infrastructure.persistence.repository.SpringDataTaskCustomFieldValueRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class TaskCustomFieldValueRepositoryImpl implements TaskCustomFieldValueRepository {

    private final SpringDataTaskCustomFieldValueRepository delegate;

    @Override
    public TaskCustomFieldValue save(TaskCustomFieldValue value) {
        return toDomain(delegate.save(toJpa(value)));
    }

    @Override
    public List<TaskCustomFieldValue> findByTaskId(String taskId) {
        return delegate.findByIdTaskId(taskId).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<TaskCustomFieldValue> findByTaskIdAndFieldId(String taskId, String fieldId) {
        return delegate.findById(new TaskCustomFieldValueJpaId(taskId, fieldId)).map(this::toDomain);
    }

    @Override
    @Transactional
    public void deleteByTaskIdAndFieldId(String taskId, String fieldId) {
        delegate.deleteByIdTaskIdAndIdFieldId(taskId, fieldId);
    }

    private TaskCustomFieldValueJpaEntity toJpa(TaskCustomFieldValue source) {
        TaskCustomFieldValueJpaEntity target = new TaskCustomFieldValueJpaEntity();
        target.setId(new TaskCustomFieldValueJpaId(source.getTaskId(), source.getFieldId()));
        target.setValue(source.getValue());
        target.setUpdatedAt(source.getUpdatedAt());
        return target;
    }

    private TaskCustomFieldValue toDomain(TaskCustomFieldValueJpaEntity source) {
        TaskCustomFieldValue target = new TaskCustomFieldValue();
        target.setTaskId(source.getId().getTaskId());
        target.setFieldId(source.getId().getFieldId());
        target.setValue(source.getValue());
        target.setUpdatedAt(source.getUpdatedAt());
        return target;
    }
}
