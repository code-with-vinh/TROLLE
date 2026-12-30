package mss.kanban.usersservice.domain.repository;

import mss.kanban.usersservice.domain.entity.TwoFactorCredential;

import java.util.Optional;

public interface TwoFactorCredentialRepository {

    Optional<TwoFactorCredential> findByUserId(String userId);

    TwoFactorCredential save(TwoFactorCredential credential);

    void deleteByUserId(String userId);
}
