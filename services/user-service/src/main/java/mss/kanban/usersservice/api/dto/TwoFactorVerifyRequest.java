package mss.kanban.usersservice.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TwoFactorVerifyRequest(
        @NotBlank
        @Size(max = 64)
        String code
) {
}
