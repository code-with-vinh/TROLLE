package mss.kanban.usersservice.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.usersservice.domain.entity.EmailVerification;
import mss.kanban.usersservice.domain.repository.EmailVerificationRepository;
import mss.kanban.usersservice.infrastructure.persistence.repository.SpringDataEmailVerificationRepository;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class EmailVerificationRepositoryImpl implements EmailVerificationRepository {

    private final SpringDataEmailVerificationRepository delegate;
    private final UserPersistenceMapper mapper;

    @Override
    public EmailVerification save(EmailVerification verification) {
        return mapper.toDomain(delegate.save(mapper.toJpa(verification)));
    }

    @Override
    public Optional<EmailVerification> findByTokenHashAndUsedAtIsNull(String tokenHash) {
        return delegate.findByTokenHashAndUsedAtIsNull(tokenHash).map(mapper::toDomain);
    }

    @Override
    public Optional<EmailVerification> findByTokenHashAndTypeAndUsedAtIsNull(String tokenHash, String type) {
        return delegate.findByTokenHashAndTypeAndUsedAtIsNull(tokenHash, type).map(mapper::toDomain);
    }

    @Override
    public List<EmailVerification> findAllByUserIdAndTypeAndUsedAtIsNull(String userId, String type) {
        return delegate.findAllByUserIdAndTypeAndUsedAtIsNull(userId, type).stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteAllByExpiresAtBefore(OffsetDateTime expiresAt) {
        delegate.deleteAllByExpiresAtBefore(expiresAt);
    }
}
