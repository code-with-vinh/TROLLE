package mss.kanban.usersservice.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.usersservice.domain.entity.OAuthProvider;
import mss.kanban.usersservice.domain.repository.OAuthProviderRepository;
import mss.kanban.usersservice.infrastructure.persistence.repository.SpringDataOAuthProviderRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OAuthProviderRepositoryImpl implements OAuthProviderRepository {

    private final SpringDataOAuthProviderRepository delegate;
    private final UserPersistenceMapper mapper;

    @Override
    public OAuthProvider save(OAuthProvider provider) {
        return mapper.toDomain(delegate.save(mapper.toJpa(provider)));
    }

    @Override
    public List<OAuthProvider> findAllByUserId(String userId) {
        return delegate.findAllByUserId(userId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<OAuthProvider> findByProviderAndProviderUserId(String provider, String providerUserId) {
        return delegate.findByProviderAndProviderUserId(provider, providerUserId).map(mapper::toDomain);
    }
}
