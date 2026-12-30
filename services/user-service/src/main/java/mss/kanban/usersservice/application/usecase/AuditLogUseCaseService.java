package mss.kanban.usersservice.application.usecase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mss.kanban.usersservice.application.dto.AuditLogResult;
import mss.kanban.usersservice.domain.entity.AuditLog;
import mss.kanban.usersservice.domain.repository.AuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogUseCaseService implements AuditLogUseCase {

    private final AuditLogRepository auditLogRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(String userId, String action, String detail, String ipAddress) {
        if (!StringUtils.hasText(userId) || !StringUtils.hasText(action)) {
            return;
        }
        try {
            auditLogRepository.save(AuditLog.of(userId, action, detail, normalizeIp(ipAddress)));
        } catch (Exception ex) {
            // Auditing must never break the primary operation.
            log.warn("Failed to record audit event action={} userId={}: {}", action, userId, ex.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResult> getMyAuditLog(String userId, Pageable pageable) {
        return auditLogRepository.findByUserId(userId, pageable).map(AuditLogResult::from);
    }

    private String normalizeIp(String ip) {
        if (!StringUtils.hasText(ip)) {
            return null;
        }
        return ip.split(",")[0].trim();
    }
}
