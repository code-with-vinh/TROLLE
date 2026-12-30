package mss.kanban.notificationservice.infrastructure.persistence.repository;

import mss.kanban.notificationservice.infrastructure.persistence.entity.NotificationPreferenceJpaEntity;
import mss.kanban.notificationservice.infrastructure.persistence.entity.NotificationPreferenceJpaId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataNotificationPreferenceRepository
        extends JpaRepository<NotificationPreferenceJpaEntity, NotificationPreferenceJpaId> {
    List<NotificationPreferenceJpaEntity> findByIdUserId(String userId);
}
