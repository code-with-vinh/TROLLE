package mss.kanban.notificationservice.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * N-06: cập nhật cài đặt thông báo. Body khớp {@code docs/API-SPEC.md §2 N-06}:
 * mảng {@code preferences}, mỗi item có notifType + 3 cờ (đều NotNull).
 */
public record UpdatePreferencesRequest(
        @NotEmpty @Valid List<Preference> preferences
) {

    public record Preference(
            @NotBlank String notifType,
            @NotNull Boolean inAppEnabled,
            @NotNull Boolean emailEnabled,
            @NotNull Boolean pushEnabled
    ) {
    }
}
