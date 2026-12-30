package mss.kanban.usersservice.application.dto;

import mss.kanban.usersservice.domain.entity.UserProfile;

import java.time.OffsetDateTime;

public record UserProfileResult(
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
    public static UserProfileResult from(UserProfile profile) {
        if (profile == null) {
            return null;
        }
        return new UserProfileResult(
                profile.getUserId(),
                profile.getDisplayName(),
                profile.getFullName(),
                profile.getAvatarUrl(),
                profile.getBio(),
                profile.getJobTitle(),
                profile.getPhoneNumber(),
                profile.getTimezone(),
                profile.getLocale(),
                profile.getOnboardedAt(),
                profile.getUpdatedAt()
        );
    }
}
