package mss.kanban.usersservice.application.command;

public record SocialLoginCommand(
    String provider,        // "google", "github"
    String providerUserId,  // provider's stable user id (Google subject / GitHub numeric id)
    String email,
    String displayName
) {}
