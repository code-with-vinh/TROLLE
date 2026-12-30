package mss.kanban.usersservice.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.usersservice.domain.entity.RefreshToken;
import mss.kanban.usersservice.domain.repository.RefreshTokenRepository;
import mss.kanban.usersservice.infrastructure.persistence.repository.SpringDataRefreshTokenRepository;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class RefreshTokenRepositoryImpl implements RefreshTokenRepository {

    private final SpringDataRefreshTokenRepository delegate;
    private final UserPersistenceMapper mapper;

    @Override
    public RefreshToken save(RefreshToken token) {
        return mapper.toDomain(delegate.save(mapper.toJpa(token)));
    }

    @Override
    public Optional<RefreshToken> findById(String id) {
        return delegate.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<RefreshToken> findAllByUserIdAndRevokedAtIsNull(String userId) {
        return delegate.findAllByUserIdAndRevokedAtIsNull(userId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<RefreshToken> findByTokenHash(String tokenHash) {
        return delegate.findByTokenHash(tokenHash).map(mapper::toDomain);
    }

    @Override
    public Optional<RefreshToken> findByTokenHashAndRevokedAtIsNull(String tokenHash) {
        return delegate.findByTokenHashAndRevokedAtIsNull(tokenHash).map(mapper::toDomain);
    }

    @Override
    public void deleteAllByExpiresAtBefore(OffsetDateTime expiresAt) {
        delegate.deleteAllByExpiresAtBefore(expiresAt);
    }

    @Override
    public List<RefreshToken> findAllByUserIdAndRevokedAtIsNullAndExpiresAtAfter(String userId, OffsetDateTime expiresAt) {
        return delegate.findAllByUserIdAndRevokedAtIsNullAndExpiresAtAfter(userId, expiresAt)
                .stream().map(mapper::toDomain).toList();
    }
}
