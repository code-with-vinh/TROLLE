package mss.kanban.usersservice.api.dto;

import java.time.OffsetDateTime;

public record UserResponse(
        String id,
        String email,
        String role,
        boolean active,
        boolean emailVerified,
        OffsetDateTime lastLoginAt,
        OffsetDateTime deletedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        UserProfileResponse profile
) {
}
