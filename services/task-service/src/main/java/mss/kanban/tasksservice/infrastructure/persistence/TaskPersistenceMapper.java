package mss.kanban.tasksservice.infrastructure.persistence;

import mss.kanban.tasksservice.domain.aggregate.Task;
import mss.kanban.tasksservice.domain.entity.Attachment;
import mss.kanban.tasksservice.domain.entity.Comment;
import mss.kanban.tasksservice.domain.entity.Label;
import mss.kanban.tasksservice.domain.entity.TaskActivityLog;
import mss.kanban.tasksservice.domain.entity.TaskChecklist;
import mss.kanban.tasksservice.domain.entity.TaskLabel;
import mss.kanban.tasksservice.domain.entity.TaskWatcher;
import mss.kanban.tasksservice.domain.vo.TaskLabelId;
import mss.kanban.tasksservice.domain.vo.TaskWatcherId;
import mss.kanban.tasksservice.infrastructure.persistence.entity.AttachmentJpaEntity;
import mss.kanban.tasksservice.infrastructure.persistence.entity.CommentJpaEntity;
import mss.kanban.tasksservice.infrastructure.persistence.entity.LabelJpaEntity;
import mss.kanban.tasksservice.infrastructure.persistence.entity.TaskActivityLogJpaEntity;
import mss.kanban.tasksservice.infrastructure.persistence.entity.TaskChecklistJpaEntity;
import mss.kanban.tasksservice.infrastructure.persistence.entity.TaskJpaEntity;
import mss.kanban.tasksservice.infrastructure.persistence.entity.TaskLabelJpaEntity;
import mss.kanban.tasksservice.infrastructure.persistence.entity.TaskLabelJpaId;
import mss.kanban.tasksservice.infrastructure.persistence.entity.TaskWatcherJpaEntity;
import mss.kanban.tasksservice.infrastructure.persistence.entity.TaskWatcherJpaId;
import org.springframework.stereotype.Component;

@Component
public class TaskPersistenceMapper {

    public Task toDomain(TaskJpaEntity source) {
        if (source == null) {
            return null;
        }
        Task target = new Task();
        target.setId(source.getId());
        target.setCreatedAt(source.getCreatedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        target.setColumnId(source.getColumnId());
        target.setBoardId(source.getBoardId());
        target.setTitle(source.getTitle());
        target.setDescription(source.getDescription());
        target.setPosition(source.getPosition());
        target.setPriority(source.getPriority());
        target.setStartDate(source.getStartDate());
        target.setDueDate(source.getDueDate());
        target.setEstimatedHours(source.getEstimatedHours());
        target.setActualHours(source.getActualHours());
        target.setAssigneeId(source.getAssigneeId());
        target.setCreatedBy(source.getCreatedBy());
        target.setStoryPoints(source.getStoryPoints());
        target.setBlocked(source.isBlocked());
        target.setBlockedReason(source.getBlockedReason());
        target.setDeletedAt(source.getDeletedAt());
        return target;
    }

    public TaskJpaEntity toJpa(Task source) {
        TaskJpaEntity target = new TaskJpaEntity();
        target.setId(source.getId());
        target.setCreatedAt(source.getCreatedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        target.setColumnId(source.getColumnId());
        target.setBoardId(source.getBoardId());
        target.setTitle(source.getTitle());
        target.setDescription(source.getDescription());
        target.setPosition(source.getPosition());
        target.setPriority(source.getPriority());
        target.setStartDate(source.getStartDate());
        target.setDueDate(source.getDueDate());
        target.setEstimatedHours(source.getEstimatedHours());
        target.setActualHours(source.getActualHours());
        target.setAssigneeId(source.getAssigneeId());
        target.setCreatedBy(source.getCreatedBy());
        target.setStoryPoints(source.getStoryPoints());
        target.setBlocked(source.isBlocked());
        target.setBlockedReason(source.getBlockedReason());
        target.setDeletedAt(source.getDeletedAt());
        return target;
    }

    public Label toDomain(LabelJpaEntity source) {
        Label target = new Label();
        target.setId(source.getId());
        target.setBoardId(source.getBoardId());
        target.setName(source.getName());
        target.setColor(source.getColor());
        target.setCreatedAt(source.getCreatedAt());
        return target;
    }

    public LabelJpaEntity toJpa(Label source) {
        LabelJpaEntity target = new LabelJpaEntity();
        target.setId(source.getId());
        target.setBoardId(source.getBoardId());
        target.setName(source.getName());
        target.setColor(source.getColor());
        target.setCreatedAt(source.getCreatedAt());
        return target;
    }

    public TaskLabel toDomain(TaskLabelJpaEntity source) {
        TaskLabel target = new TaskLabel();
        target.setId(toDomain(source.getId()));
        return target;
    }

    public TaskLabelJpaEntity toJpa(TaskLabel source) {
        TaskLabelJpaEntity target = new TaskLabelJpaEntity();
        target.setId(toJpa(source.getId()));
        return target;
    }

    public TaskLabelId toDomain(TaskLabelJpaId source) {
        TaskLabelId target = new TaskLabelId();
        target.setTaskId(source.getTaskId());
        target.setLabelId(source.getLabelId());
        return target;
    }

    public TaskLabelJpaId toJpa(TaskLabelId source) {
        TaskLabelJpaId target = new TaskLabelJpaId();
        target.setTaskId(source.getTaskId());
        target.setLabelId(source.getLabelId());
        return target;
    }

    public Comment toDomain(CommentJpaEntity source) {
        Comment target = new Comment();
        target.setId(source.getId());
        target.setCreatedAt(source.getCreatedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        target.setTaskId(source.getTaskId());
        target.setParentId(source.getParentId());
        target.setAuthorId(source.getAuthorId());
        target.setAuthorName(source.getAuthorName());
        target.setAuthorAvatar(source.getAuthorAvatar());
        target.setContent(source.getContent());
        target.setEdited(source.isEdited());
        target.setDeletedAt(source.getDeletedAt());
        return target;
    }

    public CommentJpaEntity toJpa(Comment source) {
        CommentJpaEntity target = new CommentJpaEntity();
        target.setId(source.getId());
        target.setCreatedAt(source.getCreatedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        target.setTaskId(source.getTaskId());
        target.setParentId(source.getParentId());
        target.setAuthorId(source.getAuthorId());
        target.setAuthorName(source.getAuthorName());
        target.setAuthorAvatar(source.getAuthorAvatar());
        target.setContent(source.getContent());
        target.setEdited(source.isEdited());
        target.setDeletedAt(source.getDeletedAt());
        return target;
    }

    public Attachment toDomain(AttachmentJpaEntity source) {
        Attachment target = new Attachment();
        target.setId(source.getId());
        target.setCreatedAt(source.getCreatedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        target.setTaskId(source.getTaskId());
        target.setFileName(source.getFileName());
        target.setFileUrl(source.getFileUrl());
        target.setFileSize(source.getFileSize());
        target.setUploadedBy(source.getUploadedBy());
        return target;
    }

    public AttachmentJpaEntity toJpa(Attachment source) {
        AttachmentJpaEntity target = new AttachmentJpaEntity();
        target.setId(source.getId());
        target.setCreatedAt(source.getCreatedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        target.setTaskId(source.getTaskId());
        target.setFileName(source.getFileName());
        target.setFileUrl(source.getFileUrl());
        target.setFileSize(source.getFileSize());
        target.setUploadedBy(source.getUploadedBy());
        return target;
    }

    public TaskChecklist toDomain(TaskChecklistJpaEntity source) {
        TaskChecklist target = new TaskChecklist();
        target.setId(source.getId());
        target.setCreatedAt(source.getCreatedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        target.setTaskId(source.getTaskId());
        target.setTitle(source.getTitle());
        target.setDone(source.isDone());
        target.setPosition(source.getPosition());
        target.setAssigneeId(source.getAssigneeId());
        target.setDueDate(source.getDueDate());
        return target;
    }

    public TaskChecklistJpaEntity toJpa(TaskChecklist source) {
        TaskChecklistJpaEntity target = new TaskChecklistJpaEntity();
        target.setId(source.getId());
        target.setCreatedAt(source.getCreatedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        target.setTaskId(source.getTaskId());
        target.setTitle(source.getTitle());
        target.setDone(source.isDone());
        target.setPosition(source.getPosition());
        target.setAssigneeId(source.getAssigneeId());
        target.setDueDate(source.getDueDate());
        return target;
    }

    public TaskWatcher toDomain(TaskWatcherJpaEntity source) {
        TaskWatcher target = new TaskWatcher();
        target.setId(toDomain(source.getId()));
        target.setWatchedAt(source.getWatchedAt());
        return target;
    }

    public TaskWatcherJpaEntity toJpa(TaskWatcher source) {
        TaskWatcherJpaEntity target = new TaskWatcherJpaEntity();
        target.setId(toJpa(source.getId()));
        target.setWatchedAt(source.getWatchedAt());
        return target;
    }

    public TaskWatcherId toDomain(TaskWatcherJpaId source) {
        TaskWatcherId target = new TaskWatcherId();
        target.setTaskId(source.getTaskId());
        target.setUserId(source.getUserId());
        return target;
    }

    public TaskWatcherJpaId toJpa(TaskWatcherId source) {
        TaskWatcherJpaId target = new TaskWatcherJpaId();
        target.setTaskId(source.getTaskId());
        target.setUserId(source.getUserId());
        return target;
    }

    public TaskActivityLog toDomain(TaskActivityLogJpaEntity source) {
        TaskActivityLog target = new TaskActivityLog();
        target.setId(source.getId());
        target.setTaskId(source.getTaskId());
        target.setBoardId(source.getBoardId());
        target.setActorId(source.getActorId());
        target.setActorName(source.getActorName());
        target.setAction(source.getAction());
        target.setOldValue(source.getOldValue());
        target.setNewValue(source.getNewValue());
        target.setOccurredAt(source.getOccurredAt());
        return target;
    }

    public TaskActivityLogJpaEntity toJpa(TaskActivityLog source) {
        TaskActivityLogJpaEntity target = new TaskActivityLogJpaEntity();
        target.setId(source.getId());
        target.setTaskId(source.getTaskId());
        target.setBoardId(source.getBoardId());
        target.setActorId(source.getActorId());
        target.setActorName(source.getActorName());
        target.setAction(source.getAction());
        target.setOldValue(source.getOldValue());
        target.setNewValue(source.getNewValue());
        target.setOccurredAt(source.getOccurredAt());
        return target;
    }
}
