package mss.kanban.usersservice.api.dto;

import java.time.OffsetDateTime;

public record AuditLogResponse(
        String id,
        String action,
        String detail,
        String ipAddress,
        OffsetDateTime createdAt
) {
}
