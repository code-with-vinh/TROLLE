package mss.kanban.notificationservice.infrastructure.persistence;

import mss.kanban.notificationservice.domain.aggregate.Notification;
import mss.kanban.notificationservice.domain.entity.NotificationPreference;
import mss.kanban.notificationservice.domain.vo.NotificationPreferenceId;
import mss.kanban.notificationservice.infrastructure.persistence.entity.NotificationJpaEntity;
import mss.kanban.notificationservice.infrastructure.persistence.entity.NotificationPreferenceJpaEntity;
import mss.kanban.notificationservice.infrastructure.persistence.entity.NotificationPreferenceJpaId;
import org.springframework.stereotype.Component;

@Component
public class NotificationPersistenceMapper {

    public Notification toDomain(NotificationJpaEntity source) {
        Notification target = new Notification();
        target.setId(source.getId());
        target.setRecipientId(source.getRecipientId());
        target.setActorId(source.getActorId());
        target.setActorName(source.getActorName());
        target.setType(source.getType());
        target.setTitle(source.getTitle());
        target.setMessage(source.getMessage());
        target.setRefType(source.getRefType());
        target.setRefId(source.getRefId());
        target.setRefBoardId(source.getRefBoardId());
        target.setMetadata(source.getMetadata());
        target.setRead(source.isRead());
        target.setReadAt(source.getReadAt());
        target.setEmailSent(source.isEmailSent());
        target.setEmailSentAt(source.getEmailSentAt());
        target.setCreatedAt(source.getCreatedAt());
        target.setVersion(source.getVersion());
        target.setDedupKey(source.getDedupKey());
        return target;
    }

    public NotificationJpaEntity toJpa(Notification source) {
        NotificationJpaEntity target = new NotificationJpaEntity();
        target.setId(source.getId());
        target.setRecipientId(source.getRecipientId());
        target.setActorId(source.getActorId());
        target.setActorName(source.getActorName());
        target.setType(source.getType());
        target.setTitle(source.getTitle());
        target.setMessage(source.getMessage());
        target.setRefType(source.getRefType());
        target.setRefId(source.getRefId());
        target.setRefBoardId(source.getRefBoardId());
        target.setMetadata(source.getMetadata());
        target.setRead(source.isRead());
        target.setReadAt(source.getReadAt());
        target.setEmailSent(source.isEmailSent());
        target.setEmailSentAt(source.getEmailSentAt());
        target.setCreatedAt(source.getCreatedAt());
        target.setVersion(source.getVersion());
        target.setDedupKey(source.getDedupKey());
        return target;
    }

    public NotificationPreference toDomain(NotificationPreferenceJpaEntity source) {
        NotificationPreference target = new NotificationPreference();
        target.setId(toDomain(source.getId()));
        target.setInAppEnabled(source.isInAppEnabled());
        target.setEmailEnabled(source.isEmailEnabled());
        target.setPushEnabled(source.isPushEnabled());
        return target;
    }

    public NotificationPreferenceJpaEntity toJpa(NotificationPreference source) {
        NotificationPreferenceJpaEntity target = new NotificationPreferenceJpaEntity();
        target.setId(toJpa(source.getId()));
        target.setInAppEnabled(source.isInAppEnabled());
        target.setEmailEnabled(source.isEmailEnabled());
        target.setPushEnabled(source.isPushEnabled());
        return target;
    }

    public NotificationPreferenceId toDomain(NotificationPreferenceJpaId source) {
        return new NotificationPreferenceId(source.getUserId(), source.getNotifType());
    }

    public NotificationPreferenceJpaId toJpa(NotificationPreferenceId source) {
        NotificationPreferenceJpaId target = new NotificationPreferenceJpaId();
        target.setUserId(source.getUserId());
        target.setNotifType(source.getNotifType());
        return target;
    }
}
