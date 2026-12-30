package mss.kanban.usersservice.api.dto;

public record PublicUserResponse(
        String id,
        String email,
        String displayName,
        String fullName,
        String avatarUrl,
        String bio,
        String jobTitle
) {
}
