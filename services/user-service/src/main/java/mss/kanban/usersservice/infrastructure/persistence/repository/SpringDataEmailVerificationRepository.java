package mss.kanban.usersservice.infrastructure.persistence.repository;

import mss.kanban.usersservice.infrastructure.persistence.entity.EmailVerificationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface SpringDataEmailVerificationRepository extends JpaRepository<EmailVerificationJpaEntity, String> {
    Optional<EmailVerificationJpaEntity> findByTokenHashAndUsedAtIsNull(String tokenHash);
    Optional<EmailVerificationJpaEntity> findByTokenHashAndTypeAndUsedAtIsNull(String tokenHash, String type);
    List<EmailVerificationJpaEntity> findAllByUserIdAndTypeAndUsedAtIsNull(String userId, String type);
    void deleteAllByExpiresAtBefore(OffsetDateTime expiresAt);
}
