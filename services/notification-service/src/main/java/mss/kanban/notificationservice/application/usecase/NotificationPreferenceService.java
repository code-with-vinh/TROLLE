package mss.kanban.notificationservice.application.usecase;

import lombok.RequiredArgsConstructor;
import mss.kanban.notificationservice.api.dto.NotificationPreferenceResponse;
import mss.kanban.notificationservice.api.dto.UpdatePreferencesRequest;
import mss.kanban.notificationservice.domain.entity.NotificationPreference;
import mss.kanban.notificationservice.domain.repository.NotificationPreferencePort;
import mss.kanban.notificationservice.domain.vo.NotificationPreferenceId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationPreferenceService implements NotificationPreferenceUseCase {

    /** Các loại thông báo hợp lệ (khớp CHECK constraint trong schema). */
    private static final List<String> KNOWN_TYPES =
            List.of("TASK_ASSIGNED", "USER_MENTIONED", "TASK_MOVED", "TASK_CREATED");

    private final NotificationPreferencePort preferencePort;

    @Override
    @Transactional(readOnly = true)
    public List<NotificationPreferenceResponse> getPreferences(String userId) {
        String uid = require(userId);
        Map<String, NotificationPreference> byType = preferencePort.findByUser(uid).stream()
                .collect(Collectors.toMap(p -> p.getId().getNotifType(), Function.identity(), (a, b) -> a));

        return KNOWN_TYPES.stream()
                .map(type -> {
                    NotificationPreference p = byType.get(type);
                    if (p != null) {
                        return new NotificationPreferenceResponse(
                                type, p.isInAppEnabled(), p.isEmailEnabled(), p.isPushEnabled());
                    }
                    // mặc định theo schema: in-app + email bật, push tắt
                    return new NotificationPreferenceResponse(type, true, true, false);
                })
                .toList();
    }

    @Override
    @Transactional
    public List<NotificationPreferenceResponse> updatePreferences(String userId, UpdatePreferencesRequest request) {
        String uid = require(userId);
        if (request == null || request.preferences() == null) {
            return getPreferences(uid);
        }
        for (UpdatePreferencesRequest.Preference item : request.preferences()) {
            String type = item.notifType();
            if (!KNOWN_TYPES.contains(type)) {
                throw new IllegalArgumentException("Unsupported notif_type: " + type);
            }
            NotificationPreference pref = preferencePort.find(uid, type).orElseGet(() -> newPreference(uid, type));
            if (item.inAppEnabled() != null) {
                pref.setInAppEnabled(item.inAppEnabled());
            }
            if (item.emailEnabled() != null) {
                pref.setEmailEnabled(item.emailEnabled());
            }
            if (item.pushEnabled() != null) {
                pref.setPushEnabled(item.pushEnabled());
            }
            preferencePort.save(pref);
        }
        return getPreferences(uid);
    }

    private static NotificationPreference newPreference(String userId, String notifType) {
        NotificationPreference pref = new NotificationPreference();
        pref.setId(NotificationPreferenceId.of(userId, notifType));
        return pref;
    }

    private static String require(String userId) {
        if (!StringUtils.hasText(userId)) {
            throw new IllegalArgumentException("userId is required.");
        }
        return userId.trim();
    }
}
