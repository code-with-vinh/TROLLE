package mss.kanban.usersservice.domain.repository;

import mss.kanban.usersservice.domain.entity.OAuthProvider;

import java.util.List;
import java.util.Optional;

public interface OAuthProviderRepository {

    OAuthProvider save(OAuthProvider provider);

    List<OAuthProvider> findAllByUserId(String userId);

    Optional<OAuthProvider> findByProviderAndProviderUserId(String provider, String providerUserId);
}
