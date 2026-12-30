package mss.kanban.usersservice.infrastructure.persistence.repository;

import mss.kanban.usersservice.infrastructure.persistence.entity.OAuthProviderJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataOAuthProviderRepository extends JpaRepository<OAuthProviderJpaEntity, String> {
    List<OAuthProviderJpaEntity> findAllByUserId(String userId);
    Optional<OAuthProviderJpaEntity> findByProviderAndProviderUserId(String provider, String providerUserId);
}
