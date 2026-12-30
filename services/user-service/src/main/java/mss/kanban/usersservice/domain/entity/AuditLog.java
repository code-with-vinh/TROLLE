package mss.kanban.usersservice.domain.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

/** A single security/account audit event for a user. */
@Getter
@Setter
@NoArgsConstructor
public class AuditLog {
    private String id;
    private String userId;
    private String action;
    private String detail;
    private String ipAddress;
    private OffsetDateTime createdAt;

    public static AuditLog of(String userId, String action, String detail, String ipAddress) {
        AuditLog log = new AuditLog();
        log.userId = userId;
        log.action = action;
        log.detail = detail;
        log.ipAddress = ipAddress;
        return log;
    }
}
