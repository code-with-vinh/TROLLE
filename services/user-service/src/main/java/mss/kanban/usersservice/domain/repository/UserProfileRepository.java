package mss.kanban.usersservice.domain.repository;

import mss.kanban.usersservice.domain.entity.UserProfile;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserProfileRepository {

    UserProfile save(UserProfile profile);

    Optional<UserProfile> findById(String userId);

    List<UserProfile> findAllByUserIdIn(Collection<String> userIds);
}
