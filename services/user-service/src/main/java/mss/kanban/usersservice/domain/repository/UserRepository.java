package mss.kanban.usersservice.domain.repository;

import mss.kanban.usersservice.domain.aggregate.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserRepository {

    User save(User user);

    Page<User> findAllByDeletedAtIsNull(Pageable pageable);

    Optional<User> findByIdAndDeletedAtIsNull(String id);

    boolean existsByIdAndActiveTrueAndDeletedAtIsNull(String id);

    Optional<User> findByEmailIgnoreCaseAndDeletedAtIsNull(String email);

    List<User> findAllByIdInAndDeletedAtIsNull(Collection<String> ids);

    boolean existsByEmailIgnoreCaseAndDeletedAtIsNull(String email);

    List<UserSearchView> searchUsersForInvite(String query, Pageable pageable);
}
