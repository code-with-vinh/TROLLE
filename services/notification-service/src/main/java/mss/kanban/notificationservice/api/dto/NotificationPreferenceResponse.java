package mss.kanban.notificationservice.api.dto;

/** Cài đặt nhận thông báo theo từng loại (N-05/N-06). */
public record NotificationPreferenceResponse(
        String notifType,
        boolean inAppEnabled,
        boolean emailEnabled,
        boolean pushEnabled
) {
}
