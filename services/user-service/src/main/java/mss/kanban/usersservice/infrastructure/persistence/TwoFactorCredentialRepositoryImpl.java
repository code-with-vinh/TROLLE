package mss.kanban.usersservice.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.usersservice.domain.entity.TwoFactorCredential;
import mss.kanban.usersservice.domain.repository.TwoFactorCredentialRepository;
import mss.kanban.usersservice.infrastructure.persistence.entity.TwoFactorCredentialJpaEntity;
import mss.kanban.usersservice.infrastructure.persistence.repository.SpringDataTwoFactorCredentialRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class TwoFactorCredentialRepositoryImpl implements TwoFactorCredentialRepository {

    private final SpringDataTwoFactorCredentialRepository delegate;

    @Override
    public Optional<TwoFactorCredential> findByUserId(String userId) {
        return delegate.findById(userId).map(this::toDomain);
    }

    @Override
    public TwoFactorCredential save(TwoFactorCredential credential) {
        return toDomain(delegate.save(toJpa(credential)));
    }

    @Override
    public void deleteByUserId(String userId) {
        delegate.deleteById(userId);
    }

    private TwoFactorCredentialJpaEntity toJpa(TwoFactorCredential source) {
        TwoFactorCredentialJpaEntity target = new TwoFactorCredentialJpaEntity();
        target.setUserId(source.getUserId());
        target.setSecret(source.getSecret());
        target.setEnabled(source.isEnabled());
        target.setConfirmedAt(source.getConfirmedAt());
        target.setCreatedAt(source.getCreatedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        return target;
    }

    private TwoFactorCredential toDomain(TwoFactorCredentialJpaEntity source) {
        TwoFactorCredential target = new TwoFactorCredential();
        target.setUserId(source.getUserId());
        target.setSecret(source.getSecret());
        target.setEnabled(source.isEnabled());
        target.setConfirmedAt(source.getConfirmedAt());
        target.setCreatedAt(source.getCreatedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        return target;
    }
}
