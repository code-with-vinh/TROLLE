package mss.kanban.notificationservice.api.dto;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * Một thông báo trả về cho client. Shape bám đúng {@code docs/API-SPEC.md §1}:
 * gom {@code actor} và {@code reference} thành object con (đúng Value Object trong DDD),
 * dùng field {@code isRead}, và KHÔNG lộ {@code recipientId} (luôn là chính người gọi).
 */
public record NotificationResponse(
        String id,
        String type,
        String title,
        String message,
        Actor actor,
        Reference reference,
        Map<String, Object> metadata,
        boolean isRead,
        OffsetDateTime readAt,
        boolean emailSent,
        OffsetDateTime emailSentAt,
        OffsetDateTime createdAt
) {

    /** VO Actor — người gây ra sự kiện (snapshot). */
    public record Actor(String id, String name) {
    }

    /** VO NotificationReference — trỏ tới TASK/BOARD/COMMENT để FE deep-link. */
    public record Reference(String type, String id, String boardId) {
    }
}
