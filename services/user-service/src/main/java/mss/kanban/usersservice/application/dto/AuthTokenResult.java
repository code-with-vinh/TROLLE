package mss.kanban.usersservice.application.dto;

import java.time.OffsetDateTime;

public record AuthTokenResult(
        String tokenType,
        String accessToken,
        OffsetDateTime accessTokenExpiresAt,
        String refreshToken,
        OffsetDateTime refreshTokenExpiresAt
) {
}
