package mss.kanban.usersservice.infrastructure.persistence.repository;

import mss.kanban.usersservice.infrastructure.persistence.entity.TwoFactorRecoveryCodeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpringDataTwoFactorRecoveryCodeRepository
        extends JpaRepository<TwoFactorRecoveryCodeJpaEntity, String> {

    Optional<TwoFactorRecoveryCodeJpaEntity> findByUserIdAndCodeHashAndUsedAtIsNull(String userId, String codeHash);

    void deleteByUserId(String userId);
}
