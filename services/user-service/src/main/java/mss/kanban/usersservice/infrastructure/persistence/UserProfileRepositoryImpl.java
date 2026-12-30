package mss.kanban.usersservice.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.usersservice.domain.entity.UserProfile;
import mss.kanban.usersservice.domain.repository.UserProfileRepository;
import mss.kanban.usersservice.infrastructure.persistence.repository.SpringDataUserProfileRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserProfileRepositoryImpl implements UserProfileRepository {

    private final SpringDataUserProfileRepository delegate;
    private final UserPersistenceMapper mapper;

    @Override
    public UserProfile save(UserProfile profile) {
        return mapper.toDomain(delegate.save(mapper.toJpa(profile)));
    }

    @Override
    public Optional<UserProfile> findById(String userId) {
        return delegate.findById(userId).map(mapper::toDomain);
    }

    @Override
    public List<UserProfile> findAllByUserIdIn(Collection<String> userIds) {
        return delegate.findAllByUserIdIn(userIds).stream().map(mapper::toDomain).toList();
    }
}
