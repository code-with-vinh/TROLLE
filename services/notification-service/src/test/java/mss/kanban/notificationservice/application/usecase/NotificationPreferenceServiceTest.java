package mss.kanban.notificationservice.application.usecase;

import mss.kanban.notificationservice.api.dto.NotificationPreferenceResponse;
import mss.kanban.notificationservice.api.dto.UpdatePreferencesRequest;
import mss.kanban.notificationservice.domain.entity.NotificationPreference;
import mss.kanban.notificationservice.domain.repository.NotificationPreferencePort;
import mss.kanban.notificationservice.domain.vo.NotificationPreferenceId;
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
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationPreferenceServiceTest {

    @Mock
    NotificationPreferencePort port;

    NotificationPreferenceService service;

    @BeforeEach
    void setUp() {
        service = new NotificationPreferenceService(port);
    }

    private NotificationPreference pref(String userId, String type, boolean inApp, boolean email, boolean push) {
        NotificationPreferenceId id = NotificationPreferenceId.of(userId, type);
        NotificationPreference p = new NotificationPreference();
        p.setId(id);
        p.setInAppEnabled(inApp);
        p.setEmailEnabled(email);
        p.setPushEnabled(push);
        return p;
    }

    @Test
    void getPreferences_returnsDefaultsForAllTypesWhenEmpty() {
        when(port.findByUser("u1")).thenReturn(List.of());

        List<NotificationPreferenceResponse> result = service.getPreferences("u1");

        assertThat(result).hasSize(4);
        assertThat(result).allMatch(NotificationPreferenceResponse::inAppEnabled);
        assertThat(result).allMatch(NotificationPreferenceResponse::emailEnabled);
        assertThat(result).noneMatch(NotificationPreferenceResponse::pushEnabled);
    }

    @Test
    void getPreferences_mergesStoredValues() {
        when(port.findByUser("u1")).thenReturn(List.of(pref("u1", "TASK_ASSIGNED", true, false, false)));

        NotificationPreferenceResponse assigned = service.getPreferences("u1").stream()
                .filter(r -> r.notifType().equals("TASK_ASSIGNED"))
                .findFirst().orElseThrow();

        assertThat(assigned.emailEnabled()).isFalse();
        assertThat(assigned.inAppEnabled()).isTrue();
    }

    @Test
    void updatePreferences_upsertsAndReturnsList() {
        when(port.find("u1", "TASK_ASSIGNED")).thenReturn(Optional.empty());
        lenient().when(port.save(any())).thenAnswer(i -> i.getArgument(0));
        when(port.findByUser("u1")).thenReturn(List.of(pref("u1", "TASK_ASSIGNED", true, false, false)));

        UpdatePreferencesRequest request = new UpdatePreferencesRequest(List.of(
                new UpdatePreferencesRequest.Preference("TASK_ASSIGNED", true, false, false)));

        List<NotificationPreferenceResponse> result = service.updatePreferences("u1", request);

        verify(port).save(any());
        assertThat(result).hasSize(4);
    }

    @Test
    void updatePreferences_rejectsUnknownType() {
        UpdatePreferencesRequest request = new UpdatePreferencesRequest(List.of(
                new UpdatePreferencesRequest.Preference("BOGUS_TYPE", true, true, false)));

        assertThatThrownBy(() -> service.updatePreferences("u1", request))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
