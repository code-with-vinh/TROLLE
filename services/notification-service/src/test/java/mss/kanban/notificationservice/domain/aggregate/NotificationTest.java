package mss.kanban.notificationservice.domain.aggregate;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit test hành vi nghiệp vụ trên Aggregate Root Notification (DDD §4.4). */
class NotificationTest {

    @Test
    void markAsRead_setsReadFlagAndTimestamp() {
        Notification n = new Notification();
        assertThat(n.isRead()).isFalse();

        n.markAsRead();

        assertThat(n.isRead()).isTrue();
        assertThat(n.getReadAt()).isNotNull();
    }

    @Test
    void markAsRead_isIdempotent_keepsOriginalTimestamp() {
        Notification n = new Notification();
        n.markAsRead();
        OffsetDateTime first = n.getReadAt();

        n.markAsRead();

        assertThat(n.getReadAt()).isEqualTo(first);
    }

    @Test
    void markAsUnread_clearsFlagAndTimestamp() {
        Notification n = new Notification();
        n.markAsRead();

        n.markAsUnread();

        assertThat(n.isRead()).isFalse();
        assertThat(n.getReadAt()).isNull();
    }

    @Test
    void markEmailSent_setsFlagAndTimestamp() {
        Notification n = new Notification();

        n.markEmailSent();

        assertThat(n.isEmailSent()).isTrue();
        assertThat(n.getEmailSentAt()).isNotNull();
    }
}
