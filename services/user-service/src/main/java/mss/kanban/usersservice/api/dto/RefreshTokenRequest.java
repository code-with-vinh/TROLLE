package mss.kanban.usersservice.api.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RefreshTokenRequest(
        @JsonProperty("refresh_token")
        @JsonAlias("refreshToken")
        @NotBlank
        @Size(max = 2048)
        String refreshToken
) {
}
