package mss.kanban.notificationservice.domain.aggregate;

import mss.kanban.notificationservice.domain.aggregate.NotificationPolicy.Channel;
import mss.kanban.notificationservice.domain.entity.NotificationPreference;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test invariant (validate) + chính sách kênh (channelsFor) của NotificationPolicy. */
class NotificationPolicyTest {

    private Notification valid() {
        Notification n = new Notification();
        n.setRecipientId("u1");
        n.setType("TASK_ASSIGNED");
        n.setTitle("Có thông báo mới");
        return n;
    }

    @Test
    void validate_passesForValidNotification() {
        assertThatNoException().isThrownBy(() -> NotificationPolicy.validate(valid()));
    }

    @Test
    void validate_requiresNonBlankTitle() {
        Notification n = valid();
        n.setTitle("  ");
        assertThatThrownBy(() -> NotificationPolicy.validate(n))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void validate_refTypeAndRefIdMustBePaired() {
        Notification n = valid();
        n.setRefType("TASK");
        n.setRefId(null);
        assertThatThrownBy(() -> NotificationPolicy.validate(n))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void validate_syncsReadAtWhenRead() {
        Notification n = valid();
        n.setRead(true);
        NotificationPolicy.validate(n);
        assertThat(n.getReadAt()).isNotNull();
    }

    @Test
    void channelsFor_nullPreference_returnsInAppAndEmail() {
        assertThat(NotificationPolicy.channelsFor(null))
                .containsExactlyInAnyOrder(Channel.IN_APP, Channel.EMAIL);
    }

    @Test
    void channelsFor_respectsFlags() {
        NotificationPreference pref = new NotificationPreference();
        pref.setInAppEnabled(true);
        pref.setEmailEnabled(false);
        pref.setPushEnabled(true);

        assertThat(NotificationPolicy.channelsFor(pref))
                .containsExactlyInAnyOrder(Channel.IN_APP, Channel.PUSH);
    }
}
