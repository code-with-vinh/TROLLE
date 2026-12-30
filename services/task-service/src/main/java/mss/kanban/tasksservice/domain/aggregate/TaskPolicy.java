package mss.kanban.tasksservice.domain.aggregate;

import java.math.BigDecimal;

public final class TaskPolicy {

    private TaskPolicy() {
    }

    public static void validate(Task task) {
        requireText(task.getColumnId(), "columnId");
        requireText(task.getBoardId(), "boardId");
        requireText(task.getTitle(), "title");
        requireText(task.getPosition(), "position");
        requireText(task.getCreatedBy(), "createdBy");
        requireNonNegative(task.getEstimatedHours(), "estimatedHours");
        requireNonNegative(task.getActualHours(), "actualHours");
        if (task.getStoryPoints() != null && task.getStoryPoints() < 0) {
            throw new IllegalArgumentException("storyPoints must be greater than or equal to 0.");
        }
        if (task.getStartDate() != null && task.getDueDate() != null && task.getStartDate().isAfter(task.getDueDate())) {
            throw new IllegalArgumentException("startDate must be before or equal to dueDate.");
        }
        if (task.isBlocked() && !hasText(task.getBlockedReason())) {
            throw new IllegalArgumentException("blockedReason is required when task is blocked.");
        }
    }

    public static String defaultPriority(String priority) {
        return hasText(priority) ? priority.trim() : "MEDIUM";
    }

    public static String trimToNull(String value) {
        return hasText(value) ? value.trim() : null;
    }

    public static String trimRequired(String value, String field) {
        requireText(value, field);
        return value.trim();
    }

    private static void requireText(String value, String field) {
        if (!hasText(value)) {
            throw new IllegalArgumentException(field + " is required.");
        }
    }

    private static void requireNonNegative(BigDecimal value, String field) {
        if (value != null && value.signum() < 0) {
            throw new IllegalArgumentException(field + " must be greater than or equal to 0.");
        }
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
