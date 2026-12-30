package mss.kanban.usersservice.api.dto;

import java.time.OffsetDateTime;

public record TwoFactorStatusResponse(
        boolean enabled,
        OffsetDateTime confirmedAt
) {
}
