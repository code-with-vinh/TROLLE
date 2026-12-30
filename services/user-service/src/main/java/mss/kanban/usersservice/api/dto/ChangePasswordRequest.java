package mss.kanban.usersservice.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "oldPassword must not be blank")
        String oldPassword,

        @NotBlank(message = "newPassword must not be blank")
        @Size(min = 6, message = "newPassword must be at least 6 characters")
        String newPassword
) {
}
