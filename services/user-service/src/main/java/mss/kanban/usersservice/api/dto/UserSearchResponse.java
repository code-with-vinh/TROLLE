package mss.kanban.usersservice.api.dto;

public record UserSearchResponse(
        String id,
        String email,
        String displayName,
        String fullName,
        String avatarUrl
) {
}
