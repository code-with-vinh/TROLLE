package mss.kanban.usersservice.domain.repository;

/**
 * Domain-level read projection for user search results.
 * Keeps the domain repository contract free of presentation (API) DTOs.
 */
public record UserSearchView(
        String id,
        String email,
        String displayName,
        String fullName,
        String avatarUrl
) {
}
