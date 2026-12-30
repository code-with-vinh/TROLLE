package mss.kanban.notificationservice.application.usecase;

import mss.kanban.notificationservice.application.event.BoardInvitationNotificationEvent;
import mss.kanban.notificationservice.application.event.TaskAssignedNotificationEvent;
import mss.kanban.notificationservice.domain.aggregate.Notification;
import mss.kanban.notificationservice.domain.aggregate.NotificationFactory;
import mss.kanban.notificationservice.domain.entity.NotificationPreference;
import mss.kanban.notificationservice.domain.repository.NotificationPersistencePort;
import mss.kanban.notificationservice.domain.repository.NotificationPreferencePort;
import mss.kanban.notificationservice.domain.vo.NotificationPreferenceId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationEventServiceTest {

    private static final LocalDateTime OCCURRED_AT = LocalDateTime.of(2026, 1, 1, 9, 0);

    @Mock
    NotificationPersistencePort notifPort;
    @Mock
    NotificationPreferencePort prefPort;
    @Mock
    NotificationEmailDispatcher emailDispatcher;
    @Mock
    mss.kanban.notificationservice.infrastructure.feign.UserServiceClient userServiceClient;

    NotificationEventService service;

    @BeforeEach
    void setUp() {
        service = new NotificationEventService(
                new NotificationFactory(), notifPort, prefPort, emailDispatcher, userServiceClient);
    }

    private NotificationPreference pref(boolean inApp, boolean email, boolean push) {
        NotificationPreferenceId id = NotificationPreferenceId.of("u2", "TASK_ASSIGNED");
        NotificationPreference preference = new NotificationPreference();
        preference.setId(id);
        preference.setInAppEnabled(inApp);
        preference.setEmailEnabled(email);
        preference.setPushEnabled(push);
        return preference;
    }

    private TaskAssignedNotificationEvent assignedEvent() {
        return new TaskAssignedNotificationEvent("u2", "u1", "An", "Fix bug", "t1", "b1", OCCURRED_AT);
    }

    private void persistAssigningId() {
        when(notifPort.saveNotification(any())).thenAnswer(invocation -> {
            Notification notification = invocation.getArgument(0);
            if (notification.getId() == null) {
                notification.setId("generated-id");
            }
            return notification;
        });
    }

    @Test
    void onTaskAssigned_persistsAndDispatchesEmail() {
        when(prefPort.find("u2", "TASK_ASSIGNED")).thenReturn(Optional.empty());
        persistAssigningId();

        service.onTaskAssigned(assignedEvent());

        verify(notifPort, atLeastOnce()).saveNotification(any());
        verify(emailDispatcher).dispatchToRecipient(eq("u2"), any(), any(), eq("generated-id"));
    }

    @Test
    void onTaskAssigned_emailOnly_dispatchesWithoutPersisting() {
        when(prefPort.find("u2", "TASK_ASSIGNED")).thenReturn(Optional.of(pref(false, true, false)));

        service.onTaskAssigned(assignedEvent());

        verify(notifPort, never()).saveNotification(any());
        // Nothing was stored, so there is no id to flag as emailed later.
        verify(emailDispatcher).dispatchToRecipient(eq("u2"), any(), any(), isNull());
    }

    @Test
    void onTaskAssigned_ignoresRedeliveredEvent() {
        when(notifPort.existsByDedupKey(any())).thenReturn(true);

        service.onTaskAssigned(assignedEvent());

        verify(notifPort, never()).saveNotification(any());
        verifyNoInteractions(prefPort, emailDispatcher);
    }

    @Test
    void onTaskAssigned_skipsWhenRecipientIsActor() {
        service.onTaskAssigned(new TaskAssignedNotificationEvent("u1", "u1", null, null, "t1", "b1", OCCURRED_AT));

        verifyNoInteractions(notifPort, prefPort, emailDispatcher);
    }

    @Test
    void onTaskAssigned_skipsWhenRecipientMissing() {
        service.onTaskAssigned(new TaskAssignedNotificationEvent(null, "u1", null, null, "t1", null, OCCURRED_AT));

        verifyNoInteractions(notifPort, prefPort, emailDispatcher);
    }

    @Test
    void onBoardInvitation_ignoresRedeliveredEvent() {
        when(notifPort.existsByDedupKey("BOARD_INVITATION|inv1|invitee@example.com")).thenReturn(true);

        service.onBoardInvitationCreated(new BoardInvitationNotificationEvent(
                "inv1", "b1", "Roadmap", "invitee@example.com", "MEMBER", "tok-1", "u1"));

        verify(notifPort, never()).saveNotification(any());
        // Không được gọi sang user-service hay gửi lại email cho lần giao trùng.
        verifyNoInteractions(userServiceClient, emailDispatcher);
    }

    @Test
    void onTaskAssigned_inAppAndEmailDisabled_doesNothing() {
        when(prefPort.find("u2", "TASK_ASSIGNED")).thenReturn(Optional.of(pref(false, false, false)));

        service.onTaskAssigned(assignedEvent());

        verify(notifPort, never()).saveNotification(any());
        verifyNoInteractions(emailDispatcher);
    }
}
