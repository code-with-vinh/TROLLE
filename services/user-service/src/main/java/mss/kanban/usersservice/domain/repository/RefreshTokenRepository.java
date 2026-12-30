package mss.kanban.usersservice.domain.repository;

import mss.kanban.usersservice.domain.entity.RefreshToken;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository {

    RefreshToken save(RefreshToken token);

    Optional<RefreshToken> findById(String id);

    List<RefreshToken> findAllByUserIdAndRevokedAtIsNull(String userId);

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    Optional<RefreshToken> findByTokenHashAndRevokedAtIsNull(String tokenHash);

    void deleteAllByExpiresAtBefore(OffsetDateTime expiresAt);

    List<RefreshToken> findAllByUserIdAndRevokedAtIsNullAndExpiresAtAfter(String userId, OffsetDateTime expiresAt);
}
