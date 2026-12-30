package mss.kanban.tasksservice.application.support;

import org.springframework.util.StringUtils;

/**
 * Small text helpers shared across task use cases.
 */
public final class TaskTextUtils {

    private TaskTextUtils() {
    }

    public static String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    public static String defaultText(String value, String fallback) {
        return StringUtils.hasText(value) ? value.trim() : fallback;
    }

    public static String trim(String value) {
        return value == null ? null : value.trim();
    }

    public static String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
