package mss.kanban.usersservice.api.dto;

import java.time.OffsetDateTime;

public record UserProfileResponse(
        String userId,
        String displayName,
        String fullName,
        String avatarUrl,
        String bio,
        String jobTitle,
        String phoneNumber,
        String timezone,
        String locale,
        OffsetDateTime onboardedAt,
        OffsetDateTime updatedAt
) {
}
