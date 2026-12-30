package mss.kanban.notificationservice.application.usecase;

import lombok.RequiredArgsConstructor;
import mss.kanban.common.exception.AccessDeniedException;
import mss.kanban.common.exception.ResourceNotFoundException;
import mss.kanban.notificationservice.api.dto.NotificationMapper;
import mss.kanban.notificationservice.api.dto.NotificationResponse;
import mss.kanban.notificationservice.api.dto.PageResponse;
import mss.kanban.notificationservice.domain.aggregate.Notification;
import mss.kanban.notificationservice.domain.aggregate.NotificationPolicy;
import mss.kanban.notificationservice.domain.repository.NotificationPersistencePort;
import mss.kanban.notificationservice.domain.repository.PageQuery;
import mss.kanban.notificationservice.domain.repository.PageResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationUseCaseService implements NotificationUseCase {

    private final NotificationPersistencePort notificationPersistencePort;
    private final NotificationMapper notificationMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> listForRecipient(String recipientId, Boolean isRead, String boardId, String type, int page, int size) {
        String rid = NotificationPolicy.trimToNull(recipientId);
        String bid = NotificationPolicy.trimToNull(boardId);
        String t = NotificationPolicy.trimToNull(type);
        PageQuery query = new PageQuery(page, size);
        PageResult<Notification> result = notificationPersistencePort.findByRecipient(rid, isRead, bid, t, query);
        List<NotificationResponse> content = result.content().stream()
                .map(notificationMapper::toResponse)
                .toList();
        return new PageResponse<>(
                content,
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages());
    }

    @Override
    @Transactional(readOnly = true)
    public long unreadCount(String recipientId) {
        return notificationPersistencePort.countUnread(NotificationPolicy.trimToNull(recipientId));
    }

    @Override
    @Transactional
    public NotificationResponse markRead(String notificationId, String recipientId) {
        Notification notification = findOwned(notificationId, recipientId);
        notification.markAsRead();
        return notificationMapper.toResponse(notificationPersistencePort.saveNotification(notification));
    }

    @Override
    @Transactional
    public NotificationResponse markUnread(String notificationId, String recipientId) {
        Notification notification = findOwned(notificationId, recipientId);
        notification.markAsUnread();
        return notificationMapper.toResponse(notificationPersistencePort.saveNotification(notification));
    }

    @Override
    @Transactional
    public int markAllRead(String recipientId) {
        List<Notification> unread = notificationPersistencePort.findUnread(NotificationPolicy.trimToNull(recipientId));
        for (Notification notification : unread) {
            notification.markAsRead();
            notificationPersistencePort.saveNotification(notification);
        }
        return unread.size();
    }

    @Override
    @Transactional
    public void deleteForRecipient(String notificationId, String recipientId) {
        notificationPersistencePort.deleteNotification(findOwned(notificationId, recipientId));
    }

    /**
     * Tìm theo id và xác thực ownership theo API-SPEC §3:
     * 404 nếu không tồn tại, 403 nếu thông báo không thuộc về recipient hiện tại.
     */
    private Notification findOwned(String notificationId, String recipientId) {
        if (!StringUtils.hasText(notificationId)) {
            throw new IllegalArgumentException("notificationId is required.");
        }
        if (!StringUtils.hasText(recipientId)) {
            throw new IllegalArgumentException("recipientId is required.");
        }
        Notification notification = notificationPersistencePort.findNotificationById(notificationId.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Notification", notificationId));
        if (!recipientId.trim().equals(notification.getRecipientId())) {
            throw new AccessDeniedException("Notification does not belong to the current user.");
        }
        return notification;
    }
}
