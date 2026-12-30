package mss.kanban.notificationservice.application.usecase;

import mss.kanban.notificationservice.api.dto.NotificationPreferenceResponse;
import mss.kanban.notificationservice.api.dto.UpdatePreferencesRequest;

import java.util.List;

public interface NotificationPreferenceUseCase {

    /** N-05: cài đặt thông báo của user (đủ 4 loại, thiếu thì trả mặc định). */
    List<NotificationPreferenceResponse> getPreferences(String userId);

    /** N-06: upsert cài đặt cho từng loại; trả về danh sách sau cập nhật. */
    List<NotificationPreferenceResponse> updatePreferences(String userId, UpdatePreferencesRequest request);
}
