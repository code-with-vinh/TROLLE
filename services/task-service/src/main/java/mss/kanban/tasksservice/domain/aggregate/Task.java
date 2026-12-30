package mss.kanban.tasksservice.domain.aggregate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
public class Task {

    private String id;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private String columnId;
    private String boardId;
    private String title;
    private String description;
    private String position;
    private String priority = "MEDIUM";
    private OffsetDateTime startDate;
    private OffsetDateTime dueDate;
    private BigDecimal estimatedHours;
    private BigDecimal actualHours;
    private String assigneeId;
    private String createdBy;
    private Short storyPoints;
    private boolean blocked = false;
    private String blockedReason;
    private OffsetDateTime deletedAt;

    public static Task create(
            String boardId,
            String columnId,
            String title,
            String description,
            String priority,
            OffsetDateTime startDate,
            OffsetDateTime dueDate,
            BigDecimal estimatedHours,
            BigDecimal actualHours,
            String assigneeId,
            String createdBy,
            Short storyPoints,
            boolean blocked,
            String blockedReason,
            String position
    ) {
        Task task = new Task();
        task.boardId = TaskPolicy.trimRequired(boardId, "boardId");
        task.columnId = TaskPolicy.trimRequired(columnId, "columnId");
        task.title = TaskPolicy.trimRequired(title, "title");
        task.description = TaskPolicy.trimToNull(description);
        task.priority = TaskPolicy.defaultPriority(priority);
        task.startDate = startDate;
        task.dueDate = dueDate;
        task.estimatedHours = estimatedHours;
        task.actualHours = actualHours;
        task.assigneeId = TaskPolicy.trimToNull(assigneeId);
        task.createdBy = TaskPolicy.trimRequired(createdBy, "createdBy");
        task.storyPoints = storyPoints;
        task.blocked = blocked;
        task.blockedReason = TaskPolicy.trimToNull(blockedReason);
        task.position = TaskPolicy.trimRequired(position, "position");
        task.normalizeBlockedState();
        TaskPolicy.validate(task);
        return task;
    }

    public void updateDetails(
            String title,
            String description,
            String priority,
            OffsetDateTime startDate,
            OffsetDateTime dueDate,
            BigDecimal estimatedHours,
            BigDecimal actualHours,
            Short storyPoints,
            Boolean blocked,
            String blockedReason
    ) {
        if (title != null && !title.trim().isEmpty()) {
            this.title = title.trim();
        }
        if (description != null) {
            this.description = TaskPolicy.trimToNull(description);
        }
        if (priority != null) {
            this.priority = TaskPolicy.defaultPriority(priority);
        }
        if (startDate != null) {
            this.startDate = startDate;
        }
        if (dueDate != null) {
            this.dueDate = dueDate;
        }
        if (estimatedHours != null) {
            this.estimatedHours = estimatedHours;
        }
        if (actualHours != null) {
            this.actualHours = actualHours;
        }
        if (storyPoints != null) {
            this.storyPoints = storyPoints;
        }
        if (blocked != null) {
            this.blocked = blocked;
        }
        if (blockedReason != null) {
            this.blockedReason = TaskPolicy.trimToNull(blockedReason);
        }
        normalizeBlockedState();
        TaskPolicy.validate(this);
    }

    public void moveTo(String columnId, String position) {
        this.columnId = TaskPolicy.trimRequired(columnId, "columnId");
        this.position = TaskPolicy.trimRequired(position, "position");
        TaskPolicy.validate(this);
    }

    public void reorder(String position) {
        this.position = TaskPolicy.trimRequired(position, "position");
        TaskPolicy.validate(this);
    }

    public void assignTo(String assigneeId) {
        this.assigneeId = TaskPolicy.trimRequired(assigneeId, "assigneeId");
        TaskPolicy.validate(this);
    }

    public void unassign() {
        this.assigneeId = null;
        TaskPolicy.validate(this);
    }

    public void softDelete(OffsetDateTime deletedAt) {
        this.deletedAt = deletedAt == null ? OffsetDateTime.now() : deletedAt;
    }

    public void restore(String fallbackPosition) {
        this.deletedAt = null;
        if (this.position == null || this.position.trim().isEmpty()) {
            this.position = TaskPolicy.trimRequired(fallbackPosition, "position");
        }
        TaskPolicy.validate(this);
    }

    private void normalizeBlockedState() {
        if (!blocked) {
            blockedReason = null;
        }
    }
}
