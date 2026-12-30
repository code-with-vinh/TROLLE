package mss.kanban.notificationservice.domain.repository;

import mss.kanban.notificationservice.domain.entity.NotificationPreference;

import java.util.List;
import java.util.Optional;

/**
 * Port truy cập cài đặt thông báo (notification_preferences).
 * Tách khỏi {@link NotificationPersistencePort} vì là aggregate khác.
 */
public interface NotificationPreferencePort {

    List<NotificationPreference> findByUser(String userId);

    Optional<NotificationPreference> find(String userId, String notifType);

    NotificationPreference save(NotificationPreference preference);
}
