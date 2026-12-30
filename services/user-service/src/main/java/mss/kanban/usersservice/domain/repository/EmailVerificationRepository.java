package mss.kanban.usersservice.domain.repository;

import mss.kanban.usersservice.domain.entity.EmailVerification;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface EmailVerificationRepository {

    EmailVerification save(EmailVerification verification);

    Optional<EmailVerification> findByTokenHashAndUsedAtIsNull(String tokenHash);

    Optional<EmailVerification> findByTokenHashAndTypeAndUsedAtIsNull(String tokenHash, String type);

    List<EmailVerification> findAllByUserIdAndTypeAndUsedAtIsNull(String userId, String type);

    void deleteAllByExpiresAtBefore(OffsetDateTime expiresAt);
}
