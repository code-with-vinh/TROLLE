package mss.kanban.usersservice.domain.repository;

import mss.kanban.usersservice.domain.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AuditLogRepository {

    AuditLog save(AuditLog log);

    Page<AuditLog> findByUserId(String userId, Pageable pageable);
}
