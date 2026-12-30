package mss.kanban.notificationservice.application.usecase;

import mss.kanban.common.exception.AccessDeniedException;
import mss.kanban.common.exception.ResourceNotFoundException;
import mss.kanban.notificationservice.api.dto.NotificationMapper;
import mss.kanban.notificationservice.api.dto.NotificationResponse;
import mss.kanban.notificationservice.api.dto.PageResponse;
import mss.kanban.notificationservice.domain.aggregate.Notification;
import mss.kanban.notificationservice.domain.repository.NotificationPersistencePort;
import mss.kanban.notificationservice.domain.repository.PageQuery;
import mss.kanban.notificationservice.domain.repository.PageResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationUseCaseServiceTest {

    @Mock
    NotificationPersistencePort port;

    NotificationUseCaseService service;

    @BeforeEach
    void setUp() {
        service = new NotificationUseCaseService(port, new NotificationMapper());
    }

    private Notification notif(String id, String recipientId) {
        Notification n = new Notification();
        n.setId(id);
        n.setRecipientId(recipientId);
        n.setType("TASK_ASSIGNED");
        n.setTitle("Title");
        return n;
    }

    @Test
    void listForRecipient_mapsPage() {
        when(port.findByRecipient(any(), any(), any(), any(), any(PageQuery.class)))
                .thenReturn(new PageResult<>(List.of(notif("n1", "u1")), 0, 20, 1, 1));

        PageResponse<NotificationResponse> page = service.listForRecipient("u1", null, null, null, 0, 20);

        assertThat(page.content()).hasSize(1);
        assertThat(page.totalElements()).isEqualTo(1);
        assertThat(page.content().get(0).id()).isEqualTo("n1");
    }

    @Test
    void listForRecipient_trimsAndForwardsFilters() {
        when(port.findByRecipient(eq("u1"), eq(false), eq("b1"), eq("TASK_ASSIGNED"), any(PageQuery.class)))
                .thenReturn(new PageResult<>(List.of(notif("n1", "u1")), 0, 20, 1, 1));

        PageResponse<NotificationResponse> page =
                service.listForRecipient(" u1 ", false, " b1 ", " TASK_ASSIGNED ", 0, 20);

        assertThat(page.content()).hasSize(1);
        verify(port).findByRecipient(eq("u1"), eq(false), eq("b1"), eq("TASK_ASSIGNED"), any(PageQuery.class));
    }

    @Test
    void unreadCount_delegatesToPort() {
        when(port.countUnread("u1")).thenReturn(7L);
        assertThat(service.unreadCount("u1")).isEqualTo(7L);
    }

    @Test
    void markRead_setsReadAndSaves() {
        when(port.findNotificationById("n1")).thenReturn(Optional.of(notif("n1", "u1")));
        when(port.saveNotification(any())).thenAnswer(i -> i.getArgument(0));

        NotificationResponse res = service.markRead("n1", "u1");

        assertThat(res.isRead()).isTrue();
        verify(port).saveNotification(any());
    }

    @Test
    void markRead_notFound_throws404() {
        when(port.findNotificationById("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.markRead("x", "u1"))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(port, never()).saveNotification(any());
    }

    @Test
    void markRead_otherOwner_throws403() {
        when(port.findNotificationById("n1")).thenReturn(Optional.of(notif("n1", "someoneElse")));

        assertThatThrownBy(() -> service.markRead("n1", "u1"))
                .isInstanceOf(AccessDeniedException.class);
        verify(port, never()).saveNotification(any());
    }

    @Test
    void markAllRead_marksEachUnread() {
        when(port.findUnread("u1")).thenReturn(List.of(notif("n1", "u1"), notif("n2", "u1")));
        when(port.saveNotification(any())).thenAnswer(i -> i.getArgument(0));

        int updated = service.markAllRead("u1");

        assertThat(updated).isEqualTo(2);
        verify(port, times(2)).saveNotification(any());
    }

    @Test
    void deleteForRecipient_deletesOwned() {
        Notification owned = notif("n1", "u1");
        when(port.findNotificationById("n1")).thenReturn(Optional.of(owned));

        service.deleteForRecipient("n1", "u1");

        verify(port).deleteNotification(owned);
    }
}
