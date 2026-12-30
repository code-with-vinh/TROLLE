package mss.kanban.notificationservice.domain.vo;

import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.io.Serializable;
import java.util.Objects;

/**
 * Immutable composite identifier for a notification preference (userId + notifType).
 */
@Getter
@EqualsAndHashCode
public final class NotificationPreferenceId implements Serializable {

    private final String userId;
    private final String notifType;

    public NotificationPreferenceId(String userId, String notifType) {
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.notifType = Objects.requireNonNull(notifType, "notifType must not be null");
    }

    public static NotificationPreferenceId of(String userId, String notifType) {
        return new NotificationPreferenceId(userId, notifType);
    }
}
