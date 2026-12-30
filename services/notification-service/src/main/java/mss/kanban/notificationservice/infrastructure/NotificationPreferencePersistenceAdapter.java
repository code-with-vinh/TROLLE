package mss.kanban.notificationservice.infrastructure;

import lombok.RequiredArgsConstructor;
import mss.kanban.notificationservice.domain.entity.NotificationPreference;
import mss.kanban.notificationservice.domain.repository.NotificationPreferencePort;
import mss.kanban.notificationservice.domain.vo.NotificationPreferenceId;
import mss.kanban.notificationservice.infrastructure.persistence.NotificationPersistenceMapper;
import mss.kanban.notificationservice.infrastructure.persistence.repository.SpringDataNotificationPreferenceRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Persistence adapter implementing {@link NotificationPreferencePort}.
 * Talks directly to Spring Data + the persistence mapper.
 */
@Component
@RequiredArgsConstructor
public class NotificationPreferencePersistenceAdapter implements NotificationPreferencePort {

    private final SpringDataNotificationPreferenceRepository delegate;
    private final NotificationPersistenceMapper mapper;

    @Override
    public List<NotificationPreference> findByUser(String userId) {
        return delegate.findByIdUserId(userId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<NotificationPreference> find(String userId, String notifType) {
        return delegate.findById(mapper.toJpa(NotificationPreferenceId.of(userId, notifType)))
                .map(mapper::toDomain);
    }

    @Override
    public NotificationPreference save(NotificationPreference preference) {
        return mapper.toDomain(delegate.save(mapper.toJpa(preference)));
    }
}
