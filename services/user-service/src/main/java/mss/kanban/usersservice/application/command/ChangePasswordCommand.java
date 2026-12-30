package mss.kanban.usersservice.application.command;

public record ChangePasswordCommand(String oldPassword, String newPassword) {
}
