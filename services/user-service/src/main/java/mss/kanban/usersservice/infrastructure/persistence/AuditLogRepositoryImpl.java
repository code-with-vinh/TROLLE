package mss.kanban.usersservice.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.usersservice.domain.entity.AuditLog;
import mss.kanban.usersservice.domain.repository.AuditLogRepository;
import mss.kanban.usersservice.infrastructure.persistence.entity.AuditLogJpaEntity;
import mss.kanban.usersservice.infrastructure.persistence.repository.SpringDataAuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class AuditLogRepositoryImpl implements AuditLogRepository {

    private final SpringDataAuditLogRepository delegate;

    @Override
    public AuditLog save(AuditLog log) {
        return toDomain(delegate.save(toJpa(log)));
    }

    @Override
    public Page<AuditLog> findByUserId(String userId, Pageable pageable) {
        return delegate.findByUserIdOrderByCreatedAtDesc(userId, pageable).map(this::toDomain);
    }

    private AuditLogJpaEntity toJpa(AuditLog source) {
        AuditLogJpaEntity target = new AuditLogJpaEntity();
        target.setId(source.getId());
        target.setUserId(source.getUserId());
        target.setAction(source.getAction());
        target.setDetail(source.getDetail());
        target.setIpAddress(source.getIpAddress());
        target.setCreatedAt(source.getCreatedAt());
        return target;
    }

    private AuditLog toDomain(AuditLogJpaEntity source) {
        AuditLog target = new AuditLog();
        target.setId(source.getId());
        target.setUserId(source.getUserId());
        target.setAction(source.getAction());
        target.setDetail(source.getDetail());
        target.setIpAddress(source.getIpAddress());
        target.setCreatedAt(source.getCreatedAt());
        return target;
    }
}
