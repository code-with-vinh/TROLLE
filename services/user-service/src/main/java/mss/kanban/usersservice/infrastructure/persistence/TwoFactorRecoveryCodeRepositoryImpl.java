package mss.kanban.usersservice.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.usersservice.domain.entity.TwoFactorRecoveryCode;
import mss.kanban.usersservice.domain.repository.TwoFactorRecoveryCodeRepository;
import mss.kanban.usersservice.infrastructure.persistence.entity.TwoFactorRecoveryCodeJpaEntity;
import mss.kanban.usersservice.infrastructure.persistence.repository.SpringDataTwoFactorRecoveryCodeRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class TwoFactorRecoveryCodeRepositoryImpl implements TwoFactorRecoveryCodeRepository {

    private final SpringDataTwoFactorRecoveryCodeRepository delegate;

    @Override
    public List<TwoFactorRecoveryCode> saveAll(List<TwoFactorRecoveryCode> codes) {
        return delegate.saveAll(codes.stream().map(this::toJpa).toList())
                .stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<TwoFactorRecoveryCode> findByUserIdAndCodeHashAndUsedAtIsNull(String userId, String codeHash) {
        return delegate.findByUserIdAndCodeHashAndUsedAtIsNull(userId, codeHash).map(this::toDomain);
    }

    @Override
    public TwoFactorRecoveryCode save(TwoFactorRecoveryCode code) {
        return toDomain(delegate.save(toJpa(code)));
    }

    @Override
    public void deleteByUserId(String userId) {
        delegate.deleteByUserId(userId);
    }

    private TwoFactorRecoveryCodeJpaEntity toJpa(TwoFactorRecoveryCode source) {
        TwoFactorRecoveryCodeJpaEntity target = new TwoFactorRecoveryCodeJpaEntity();
        target.setId(source.getId());
        target.setUserId(source.getUserId());
        target.setCodeHash(source.getCodeHash());
        target.setUsedAt(source.getUsedAt());
        target.setCreatedAt(source.getCreatedAt());
        return target;
    }

    private TwoFactorRecoveryCode toDomain(TwoFactorRecoveryCodeJpaEntity source) {
        TwoFactorRecoveryCode target = new TwoFactorRecoveryCode();
        target.setId(source.getId());
        target.setUserId(source.getUserId());
        target.setCodeHash(source.getCodeHash());
        target.setUsedAt(source.getUsedAt());
        target.setCreatedAt(source.getCreatedAt());
        return target;
    }
}
