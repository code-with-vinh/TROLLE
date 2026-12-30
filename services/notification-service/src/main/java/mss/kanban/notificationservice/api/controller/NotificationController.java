package mss.kanban.notificationservice.api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mss.kanban.common.dto.ApiResponse;
import mss.kanban.notificationservice.api.dto.NotificationPreferenceResponse;
import mss.kanban.notificationservice.api.dto.NotificationResponse;
import mss.kanban.notificationservice.api.dto.PageResponse;
import mss.kanban.notificationservice.api.dto.UpdatePreferencesRequest;
import mss.kanban.notificationservice.application.usecase.NotificationPreferenceUseCase;
import mss.kanban.notificationservice.application.usecase.NotificationUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST cho notification (N-01..N-08). Mọi thao tác dựa trên {@code X-User-Id} do API Gateway
 * inject — không tin client. Notification chỉ được <b>tạo qua event</b> (RabbitMQ), nên ở đây
 * không có endpoint tạo thủ công.
 */
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationUseCase notificationUseCase;
    private final NotificationPreferenceUseCase notificationPreferenceUseCase;

    /** N-01: danh sách thông báo của tôi (phân trang, filter is_read / boardId / type). */
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<NotificationResponse>>> listMyNotifications(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam(value = "isRead", required = false) Boolean isRead,
            @RequestParam(value = "boardId", required = false) String boardId,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                notificationUseCase.listForRecipient(userId, isRead, boardId, type, page, size)));
    }

    /** N-02: đếm số thông báo chưa đọc (badge chuông). */
    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> unreadCount(
            @RequestHeader("X-User-Id") String userId
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                Map.of("unreadCount", notificationUseCase.unreadCount(userId))));
    }

    /** N-03: đánh dấu một thông báo đã đọc. */
    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<NotificationResponse>> markRead(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable("notificationId") String notificationId
    ) {
        return ResponseEntity.ok(ApiResponse.success(notificationUseCase.markRead(notificationId, userId)));
    }

    /** N-07: đánh dấu một thông báo chưa đọc. */
    @PatchMapping("/{notificationId}/unread")
    public ResponseEntity<ApiResponse<NotificationResponse>> markUnread(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable("notificationId") String notificationId
    ) {
        return ResponseEntity.ok(ApiResponse.success(notificationUseCase.markUnread(notificationId, userId)));
    }

    /** N-04: đánh dấu tất cả đã đọc. */
    @PatchMapping("/read-all")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> markAllRead(
            @RequestHeader("X-User-Id") String userId
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                Map.of("updated", notificationUseCase.markAllRead(userId))));
    }

    /** N-05: lấy cài đặt thông báo của tôi. */
    @GetMapping("/preferences")
    public ResponseEntity<ApiResponse<List<NotificationPreferenceResponse>>> getPreferences(
            @RequestHeader("X-User-Id") String userId
    ) {
        return ResponseEntity.ok(ApiResponse.success(notificationPreferenceUseCase.getPreferences(userId)));
    }

    /** N-06: cập nhật cài đặt thông báo. */
    @PutMapping("/preferences")
    public ResponseEntity<ApiResponse<List<NotificationPreferenceResponse>>> updatePreferences(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody UpdatePreferencesRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                notificationPreferenceUseCase.updatePreferences(userId, request)));
    }

    /** N-08: xoá/ẩn một thông báo của tôi. */
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<ApiResponse<Void>> deleteNotification(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable("notificationId") String notificationId
    ) {
        notificationUseCase.deleteForRecipient(notificationId, userId);
        return ResponseEntity.ok(ApiResponse.success("Notification deleted successfully.", null));
    }
}
