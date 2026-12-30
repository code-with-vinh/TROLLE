package mss.kanban.notificationservice.infrastructure.feign;

import java.util.List;

public record BatchUsersRequest(List<String> userIds) {}
