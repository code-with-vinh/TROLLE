package mss.kanban.usersservice.infrastructure.persistence.repository;

import mss.kanban.usersservice.infrastructure.persistence.entity.AuditLogJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataAuditLogRepository extends JpaRepository<AuditLogJpaEntity, String> {
    Page<AuditLogJpaEntity> findByUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);
}
