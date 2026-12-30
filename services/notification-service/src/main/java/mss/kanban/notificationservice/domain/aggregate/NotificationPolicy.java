package mss.kanban.notificationservice.domain.aggregate;

import mss.kanban.notificationservice.domain.entity.NotificationPreference;
import org.springframework.util.StringUtils;

import java.time.OffsetDateTime;
import java.util.EnumSet;
import java.util.Set;

public final class NotificationPolicy {

    private NotificationPolicy() {
    }

    /** Các kênh phân phối thông báo. */
    public enum Channel {
        IN_APP, EMAIL, PUSH
    }

    /**
     * Domain Service (DDD §6): quyết định gửi qua kênh nào dựa trên cài đặt của recipient.
     * Không có preference (null) → mặc định theo schema: in-app + email bật, push tắt.
     */
    public static Set<Channel> channelsFor(NotificationPreference preference) {
        if (preference == null) {
            return EnumSet.of(Channel.IN_APP, Channel.EMAIL);
        }
        Set<Channel> channels = EnumSet.noneOf(Channel.class);
        if (preference.isInAppEnabled()) {
            channels.add(Channel.IN_APP);
        }
        if (preference.isEmailEnabled()) {
            channels.add(Channel.EMAIL);
        }
        if (preference.isPushEnabled()) {
            channels.add(Channel.PUSH);
        }
        return channels;
    }

    public static void validate(Notification notification) {
        requireText(notification.getRecipientId(), "recipientId");
        requireText(notification.getType(), "type");
        requireText(notification.getTitle(), "title");
        if ((notification.getRefType() == null) != (notification.getRefId() == null)) {
            throw new IllegalArgumentException("refType and refId must be provided together.");
        }
        if (notification.isRead() && notification.getReadAt() == null) {
            notification.setReadAt(OffsetDateTime.now());
        }
        if (!notification.isRead()) {
            notification.setReadAt(null);
        }
        if (notification.isEmailSent() && notification.getEmailSentAt() == null) {
            notification.setEmailSentAt(OffsetDateTime.now());
        }
        if (!notification.isEmailSent()) {
            notification.setEmailSentAt(null);
        }
    }

    public static String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private static void requireText(String value, String field) {
        if (!StringUtils.hasText(value)) {
            throw new IllegalArgumentException(field + " is required.");
        }
    }
}
