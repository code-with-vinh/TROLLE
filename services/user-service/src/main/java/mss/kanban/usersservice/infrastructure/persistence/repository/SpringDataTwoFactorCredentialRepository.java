package mss.kanban.usersservice.infrastructure.persistence.repository;

import mss.kanban.usersservice.infrastructure.persistence.entity.TwoFactorCredentialJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataTwoFactorCredentialRepository
        extends JpaRepository<TwoFactorCredentialJpaEntity, String> {
}
