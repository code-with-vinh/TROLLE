package mss.kanban.usersservice.infrastructure.persistence.repository;

import mss.kanban.usersservice.domain.repository.UserSearchView;
import mss.kanban.usersservice.infrastructure.persistence.entity.UserJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SpringDataUserRepository extends JpaRepository<UserJpaEntity, String> {
    Page<UserJpaEntity> findAllByDeletedAtIsNull(Pageable pageable);
    Optional<UserJpaEntity> findByIdAndDeletedAtIsNull(String id);
    boolean existsByIdAndActiveTrueAndDeletedAtIsNull(String id);
    Optional<UserJpaEntity> findByEmailIgnoreCaseAndDeletedAtIsNull(String email);
    List<UserJpaEntity> findAllByIdInAndDeletedAtIsNull(Collection<String> ids);
    boolean existsByEmailIgnoreCaseAndDeletedAtIsNull(String email);

    @Query("""
            select new mss.kanban.usersservice.domain.repository.UserSearchView(
                u.id,
                u.email,
                p.displayName,
                p.fullName,
                p.avatarUrl
            )
            from UserJpaEntity u
            join UserProfileJpaEntity p on p.userId = u.id
            where u.deletedAt is null
              and u.active = true
              and (
                lower(u.email) like lower(concat('%', :query, '%'))
                or lower(p.displayName) like lower(concat('%', :query, '%'))
              )
            order by
              case
                when lower(u.email) = lower(:query) then 0
                when lower(p.displayName) = lower(:query) then 1
                when lower(u.email) like lower(concat(:query, '%')) then 2
                when lower(p.displayName) like lower(concat(:query, '%')) then 3
                else 4
              end,
              p.displayName asc,
              u.email asc
            """)
    List<UserSearchView> searchUsersForInvite(@Param("query") String query, Pageable pageable);
}
