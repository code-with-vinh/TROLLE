package mss.kanban.notificationservice.domain.repository;

import mss.kanban.notificationservice.domain.aggregate.Notification;

import java.util.List;
import java.util.Optional;

public interface NotificationPersistencePort {

    Notification saveNotification(Notification notification);

    Optional<Notification> findNotificationById(String notificationId);

    void deleteNotification(Notification notification);

    /**
     * N-01: danh sách thông báo của recipient, có phân trang + các filter tùy chọn.
     * Mỗi filter null = không áp dụng (isRead / boardId / type).
     */
    PageResult<Notification> findByRecipient(String recipientId, Boolean isRead, String boardId, String type, PageQuery query);

    /** N-02: đếm số chưa đọc của recipient. */
    long countUnread(String recipientId);

    /** Lấy notification theo id nhưng phải đúng recipient (ownership check). */
    Optional<Notification> findByIdAndRecipient(String notificationId, String recipientId);

    /** N-04: tất cả notification chưa đọc của recipient (để mark read hàng loạt). */
    List<Notification> findUnread(String recipientId);

    /** True nếu sự kiện này đã được xử lý (chống trùng khi RabbitMQ redeliver). */
    boolean existsByDedupKey(String dedupKey);
}
