package mss.kanban.usersservice.infrastructure.persistence.repository;

import mss.kanban.usersservice.infrastructure.persistence.entity.RefreshTokenJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface SpringDataRefreshTokenRepository extends JpaRepository<RefreshTokenJpaEntity, String> {
    List<RefreshTokenJpaEntity> findAllByUserIdAndRevokedAtIsNull(String userId);
    Optional<RefreshTokenJpaEntity> findByTokenHash(String tokenHash);
    Optional<RefreshTokenJpaEntity> findByTokenHashAndRevokedAtIsNull(String tokenHash);
    void deleteAllByExpiresAtBefore(OffsetDateTime expiresAt);
    List<RefreshTokenJpaEntity> findAllByUserIdAndRevokedAtIsNullAndExpiresAtAfter(String userId, OffsetDateTime expiresAt);
}
