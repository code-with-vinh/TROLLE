package mss.kanban.usersservice.infrastructure.persistence.repository;

import mss.kanban.usersservice.infrastructure.persistence.entity.UserProfileJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface SpringDataUserProfileRepository extends JpaRepository<UserProfileJpaEntity, String> {
    List<UserProfileJpaEntity> findAllByUserIdIn(Collection<String> userIds);
}
