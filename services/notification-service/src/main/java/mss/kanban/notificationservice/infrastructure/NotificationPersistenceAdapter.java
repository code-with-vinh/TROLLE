package mss.kanban.notificationservice.infrastructure;

import lombok.RequiredArgsConstructor;
import mss.kanban.notificationservice.domain.aggregate.Notification;
import mss.kanban.notificationservice.domain.repository.NotificationPersistencePort;
import mss.kanban.notificationservice.domain.repository.PageQuery;
import mss.kanban.notificationservice.domain.repository.PageResult;
import mss.kanban.notificationservice.infrastructure.persistence.NotificationPersistenceMapper;
import mss.kanban.notificationservice.infrastructure.persistence.repository.SpringDataNotificationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Persistence adapter implementing {@link NotificationPersistencePort}.
 * Talks directly to Spring Data + the persistence mapper; no concrete domain repository in between.
 */
@Component
@RequiredArgsConstructor
public class NotificationPersistenceAdapter implements NotificationPersistencePort {

    private final SpringDataNotificationRepository delegate;
    private final NotificationPersistenceMapper mapper;

    @Override
    public Notification saveNotification(Notification notification) {
        return mapper.toDomain(delegate.save(mapper.toJpa(notification)));
    }

    @Override
    public Optional<Notification> findNotificationById(String notificationId) {
        return delegate.findById(notificationId).map(mapper::toDomain);
    }

    @Override
    public void deleteNotification(Notification notification) {
        delegate.delete(mapper.toJpa(notification));
    }

    @Override
    public PageResult<Notification> findByRecipient(String recipientId, Boolean isRead, String boardId, String type, PageQuery query) {
        Pageable pageable = PageRequest.of(query.page(), query.size(),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Notification> page = delegate
                .findByRecipientFiltered(recipientId, isRead, boardId, type, pageable)
                .map(mapper::toDomain);
        return new PageResult<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }

    @Override
    public long countUnread(String recipientId) {
        return delegate.countByRecipientIdAndReadFalse(recipientId);
    }

    @Override
    public Optional<Notification> findByIdAndRecipient(String notificationId, String recipientId) {
        return delegate.findByIdAndRecipientId(notificationId, recipientId).map(mapper::toDomain);
    }

    @Override
    public boolean existsByDedupKey(String dedupKey) {
        return dedupKey != null && delegate.existsByDedupKey(dedupKey);
    }

    @Override
    public List<Notification> findUnread(String recipientId) {
        return delegate.findByRecipientIdAndReadFalse(recipientId).stream().map(mapper::toDomain).toList();
    }
}
