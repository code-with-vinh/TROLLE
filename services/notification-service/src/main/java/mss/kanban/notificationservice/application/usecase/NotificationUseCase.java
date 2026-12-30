package mss.kanban.notificationservice.application.usecase;

import mss.kanban.notificationservice.api.dto.NotificationResponse;
import mss.kanban.notificationservice.api.dto.PageResponse;

/**
 * Inbound use case cho REST notification (N-01..N-08).
 * Notification được tạo qua event (RabbitMQ), nên ở đây không có thao tác tạo thủ công.
 */
public interface NotificationUseCase {

    /**
     * N-01: danh sách thông báo của recipient, phân trang + các filter tùy chọn.
     * Mỗi filter null = không áp dụng (isRead / boardId / type).
     */
    PageResponse<NotificationResponse> listForRecipient(String recipientId, Boolean isRead, String boardId, String type, int page, int size);

    /** N-02: số thông báo chưa đọc của recipient (cho badge chuông). */
    long unreadCount(String recipientId);

    /** N-03: đánh dấu một thông báo đã đọc (chỉ owner). */
    NotificationResponse markRead(String notificationId, String recipientId);

    /** N-07: đánh dấu một thông báo chưa đọc (chỉ owner). */
    NotificationResponse markUnread(String notificationId, String recipientId);

    /** N-04: đánh dấu tất cả thông báo của recipient là đã đọc; trả số bản ghi cập nhật. */
    int markAllRead(String recipientId);

    /** N-08: xoá một thông báo (chỉ owner). */
    void deleteForRecipient(String notificationId, String recipientId);
}
