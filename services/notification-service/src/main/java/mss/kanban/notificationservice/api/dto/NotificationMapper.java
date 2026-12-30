package mss.kanban.notificationservice.api.dto;

import mss.kanban.notificationservice.api.dto.NotificationResponse;
import mss.kanban.notificationservice.domain.aggregate.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getType(),
                notification.getTitle(),
                notification.getMessage(),
                new NotificationResponse.Actor(
                        notification.getActorId(),
                        notification.getActorName()),
                new NotificationResponse.Reference(
                        notification.getRefType(),
                        notification.getRefId(),
                        notification.getRefBoardId()),
                notification.getMetadata(),
                notification.isRead(),
                notification.getReadAt(),
                notification.isEmailSent(),
                notification.getEmailSentAt(),
                notification.getCreatedAt()
        );
    }
}
