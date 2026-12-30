package mss.kanban.notificationservice.api.dto;

import java.util.List;

/** Bao kết quả phân trang đơn giản cho REST (N-01). */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
