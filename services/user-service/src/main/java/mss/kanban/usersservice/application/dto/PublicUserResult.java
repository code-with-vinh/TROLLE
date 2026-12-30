package mss.kanban.usersservice.application.dto;

import mss.kanban.usersservice.domain.aggregate.User;
import mss.kanban.usersservice.domain.entity.UserProfile;

public record PublicUserResult(
        String id,
        String email,
        String displayName,
        String fullName,
        String avatarUrl,
        String bio,
        String jobTitle
) {
    public static PublicUserResult from(User user, UserProfile profile) {
        return new PublicUserResult(
                user.getId(),
                user.getEmail(),
                profile != null ? profile.getDisplayName() : null,
                profile != null ? profile.getFullName() : null,
                profile != null ? profile.getAvatarUrl() : null,
                profile != null ? profile.getBio() : null,
                profile != null ? profile.getJobTitle() : null
        );
    }
}
