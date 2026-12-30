package mss.kanban.tasksservice.mapper;

import mss.kanban.tasksservice.dto.response.ActivityResponse;
import mss.kanban.tasksservice.dto.response.AttachmentResponse;
import mss.kanban.tasksservice.dto.response.ChecklistResponse;
import mss.kanban.tasksservice.dto.response.CommentResponse;
import mss.kanban.tasksservice.dto.response.LabelResponse;
import mss.kanban.tasksservice.dto.response.TaskResponse;
import mss.kanban.tasksservice.dto.response.WatcherResponse;
import mss.kanban.tasksservice.domain.aggregate.Task;
import mss.kanban.tasksservice.domain.entity.Attachment;
import mss.kanban.tasksservice.domain.entity.Comment;
import mss.kanban.tasksservice.domain.entity.Label;
import mss.kanban.tasksservice.domain.entity.TaskActivityLog;
import mss.kanban.tasksservice.domain.entity.TaskChecklist;
import mss.kanban.tasksservice.domain.entity.TaskWatcher;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TaskMapper {

    public TaskResponse toTaskResponse(
            Task task,
            List<LabelResponse> labels,
            long checklistDone,
            long checklistTotal,
            long watcherCount
    ) {
        return new TaskResponse(
                task.getId(),
                task.getBoardId(),
                task.getColumnId(),
                task.getTitle(),
                task.getDescription(),
                task.getPosition(),
                task.getPriority(),
                task.getStartDate(),
                task.getDueDate(),
                task.getEstimatedHours(),
                task.getActualHours(),
                task.getAssigneeId(),
                task.getCreatedBy(),
                task.getStoryPoints(),
                task.isBlocked(),
                task.getBlockedReason(),
                task.getDeletedAt(),
                task.getCreatedAt(),
                task.getUpdatedAt(),
                labels,
                checklistDone,
                checklistTotal,
                watcherCount
        );
    }

    public LabelResponse toLabelResponse(Label label) {
        return new LabelResponse(label.getId(), label.getBoardId(), label.getName(), label.getColor(), label.getCreatedAt());
    }

    public CommentResponse toCommentResponse(Comment comment, List<CommentResponse> replies) {
        return new CommentResponse(
                comment.getId(),
                comment.getTaskId(),
                comment.getParentId(),
                comment.getAuthorId(),
                comment.getAuthorName(),
                comment.getAuthorAvatar(),
                comment.getContent(),
                comment.isEdited(),
                comment.getCreatedAt(),
                comment.getUpdatedAt(),
                replies
        );
    }

    public AttachmentResponse toAttachmentResponse(Attachment attachment) {
        return new AttachmentResponse(
                attachment.getId(),
                attachment.getTaskId(),
                attachment.getFileName(),
                attachment.getFileUrl(),
                attachment.getFileSize(),
                attachment.getUploadedBy(),
                attachment.getCreatedAt()
        );
    }

    public ChecklistResponse toChecklistResponse(TaskChecklist checklist) {
        return new ChecklistResponse(
                checklist.getId(),
                checklist.getTaskId(),
                checklist.getTitle(),
                checklist.isDone(),
                checklist.getPosition(),
                checklist.getAssigneeId(),
                checklist.getDueDate(),
                checklist.getCreatedAt(),
                checklist.getUpdatedAt()
        );
    }

    public WatcherResponse toWatcherResponse(TaskWatcher watcher) {
        return new WatcherResponse(watcher.getId().getTaskId(), watcher.getId().getUserId(), watcher.getWatchedAt());
    }

    public ActivityResponse toActivityResponse(TaskActivityLog activity) {
        return new ActivityResponse(
                activity.getId(),
                activity.getTaskId(),
                activity.getBoardId(),
                activity.getActorId(),
                activity.getActorName(),
                activity.getAction(),
                activity.getOldValue(),
                activity.getNewValue(),
                activity.getOccurredAt()
        );
    }
}
