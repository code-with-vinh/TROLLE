package mss.kanban.usersservice.application.dto;

import mss.kanban.usersservice.domain.entity.AuditLog;

import java.time.OffsetDateTime;

public record AuditLogResult(
        String id,
        String action,
        String detail,
        String ipAddress,
        OffsetDateTime createdAt
) {
    public static AuditLogResult from(AuditLog log) {
        return new AuditLogResult(
                log.getId(),
                log.getAction(),
                log.getDetail(),
                log.getIpAddress(),
                log.getCreatedAt()
        );
    }
}
