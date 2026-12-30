package mss.kanban.usersservice.application.command;

public record UpdateProfileCommand(
        String displayName,
        String fullName,
        String bio,
        String jobTitle,
        String phoneNumber,
        String timezone,
        String locale
) {
}
