package mss.kanban.usersservice.application.command;

public record ResetPasswordCommand(String token, String newPassword) {
}
