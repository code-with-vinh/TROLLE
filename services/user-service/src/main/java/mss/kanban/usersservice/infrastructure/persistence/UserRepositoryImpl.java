package mss.kanban.usersservice.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.usersservice.domain.aggregate.User;
import mss.kanban.usersservice.domain.repository.UserRepository;
import mss.kanban.usersservice.domain.repository.UserSearchView;
import mss.kanban.usersservice.infrastructure.persistence.repository.SpringDataUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final SpringDataUserRepository delegate;
    private final UserPersistenceMapper mapper;

    @Override
    public User save(User user) {
        return mapper.toDomain(delegate.save(mapper.toJpa(user)));
    }

    @Override
    public Page<User> findAllByDeletedAtIsNull(Pageable pageable) {
        return delegate.findAllByDeletedAtIsNull(pageable).map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByIdAndDeletedAtIsNull(String id) {
        return delegate.findByIdAndDeletedAtIsNull(id).map(mapper::toDomain);
    }

    @Override
    public boolean existsByIdAndActiveTrueAndDeletedAtIsNull(String id) {
        return delegate.existsByIdAndActiveTrueAndDeletedAtIsNull(id);
    }

    @Override
    public Optional<User> findByEmailIgnoreCaseAndDeletedAtIsNull(String email) {
        return delegate.findByEmailIgnoreCaseAndDeletedAtIsNull(email).map(mapper::toDomain);
    }

    @Override
    public List<User> findAllByIdInAndDeletedAtIsNull(Collection<String> ids) {
        return delegate.findAllByIdInAndDeletedAtIsNull(ids).stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsByEmailIgnoreCaseAndDeletedAtIsNull(String email) {
        return delegate.existsByEmailIgnoreCaseAndDeletedAtIsNull(email);
    }

    @Override
    public List<UserSearchView> searchUsersForInvite(String query, Pageable pageable) {
        return delegate.searchUsersForInvite(query, pageable);
    }
}
