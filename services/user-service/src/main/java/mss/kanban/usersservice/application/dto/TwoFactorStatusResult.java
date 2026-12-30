package mss.kanban.usersservice.application.dto;

import java.time.OffsetDateTime;

public record TwoFactorStatusResult(
        boolean enabled,
        OffsetDateTime confirmedAt
) {
}
