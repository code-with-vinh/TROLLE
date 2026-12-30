package mss.kanban.notificationservice.domain.repository;

import java.util.List;

/**
 * Framework-agnostic pagination result returned by domain ports.
 */
public record PageResult<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
