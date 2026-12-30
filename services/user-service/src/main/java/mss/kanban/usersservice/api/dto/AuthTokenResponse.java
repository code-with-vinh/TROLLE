package mss.kanban.usersservice.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.OffsetDateTime;

public record AuthTokenResponse(
        String tokenType,
        String accessToken,
        OffsetDateTime accessTokenExpiresAt,
        @JsonProperty("refresh_token")
        String refreshToken,
        OffsetDateTime refreshTokenExpiresAt
) {
}
