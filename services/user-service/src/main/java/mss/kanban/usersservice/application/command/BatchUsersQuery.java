package mss.kanban.usersservice.application.command;

import java.util.List;

public record BatchUsersQuery(List<String> userIds) {
}
