package mss.kanban.usersservice.application.command;

public record LoginCommand(
        String email,
        String password,
        String twoFactorCode,
        String deviceInfo,
        String ipAddress
) {
}
