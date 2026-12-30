package mss.kanban.usersservice.application.usecase;

import mss.kanban.usersservice.application.dto.AuditLogResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AuditLogUseCase {

    /** Records a security/account audit event (best-effort; never throws). */
    void record(String userId, String action, String detail, String ipAddress);

    Page<AuditLogResult> getMyAuditLog(String userId, Pageable pageable);
}
