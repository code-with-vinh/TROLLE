package mss.kanban.usersservice.application.dto;

import mss.kanban.usersservice.domain.aggregate.User;
import mss.kanban.usersservice.domain.entity.UserProfile;

import java.time.OffsetDateTime;

public record UserResult(
        String id,
        String email,
        String role,
        boolean active,
        boolean emailVerified,
        OffsetDateTime lastLoginAt,
        OffsetDateTime deletedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        UserProfileResult profile
) {
    public static UserResult from(User user, UserProfile profile) {
        return new UserResult(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.isActive(),
                user.isEmailVerified(),
                user.getLastLoginAt(),
                user.getDeletedAt(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                UserProfileResult.from(profile)
        );
    }
}
