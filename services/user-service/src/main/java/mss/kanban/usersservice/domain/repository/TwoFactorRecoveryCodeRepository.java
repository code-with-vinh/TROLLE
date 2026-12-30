package mss.kanban.usersservice.domain.repository;

import mss.kanban.usersservice.domain.entity.TwoFactorRecoveryCode;

import java.util.List;
import java.util.Optional;

public interface TwoFactorRecoveryCodeRepository {

    List<TwoFactorRecoveryCode> saveAll(List<TwoFactorRecoveryCode> codes);

    Optional<TwoFactorRecoveryCode> findByUserIdAndCodeHashAndUsedAtIsNull(String userId, String codeHash);

    TwoFactorRecoveryCode save(TwoFactorRecoveryCode code);

    void deleteByUserId(String userId);
}
