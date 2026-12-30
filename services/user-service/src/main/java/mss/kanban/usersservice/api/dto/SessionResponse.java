package mss.kanban.usersservice.api.dto;

import java.time.OffsetDateTime;

public record SessionResponse(
        String id,
        String deviceInfo,
        String ipAddress,
        OffsetDateTime createdAt,
        OffsetDateTime expiresAt
) {
}
