package mss.kanban.notificationservice.domain.aggregate;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationFactoryTest {

    private final NotificationFactory factory = new NotificationFactory();

    @Test
    void fromTaskAssigned_mapsAllFields() {
        Notification notification = factory.fromTaskAssigned("u2", "u1", "An", "Fix login bug", "t1", "b1");

        assertThat(notification.getRecipientId()).isEqualTo("u2");
        assertThat(notification.getActorId()).isEqualTo("u1");
        assertThat(notification.getActorName()).isEqualTo("An");
        assertThat(notification.getType()).isEqualTo("TASK_ASSIGNED");
        assertThat(notification.getRefType()).isEqualTo("TASK");
        assertThat(notification.getRefId()).isEqualTo("t1");
        assertThat(notification.getRefBoardId()).isEqualTo("b1");
        assertThat(notification.getTitle()).contains("An").contains("Fix login bug");
    }

    @Test
    void fromTaskMentioned_mapsAllFields() {
        Notification notification = factory.fromTaskMentioned("u2", "u1", "An", "Task X", "c1", "hello @u2", "b1");

        assertThat(notification.getRecipientId()).isEqualTo("u2");
        assertThat(notification.getType()).isEqualTo("USER_MENTIONED");
        assertThat(notification.getRefType()).isEqualTo("COMMENT");
        assertThat(notification.getRefId()).isEqualTo("c1");
        assertThat(notification.getMessage()).isEqualTo("hello @u2");
    }

    @Test
    void fromTaskAssigned_titleFallsBackWhenActorNameMissing() {
        Notification notification = factory.fromTaskAssigned("u2", null, null, null, null, null);

        assertThat(notification.getTitle()).contains("Ai do");
    }
}
