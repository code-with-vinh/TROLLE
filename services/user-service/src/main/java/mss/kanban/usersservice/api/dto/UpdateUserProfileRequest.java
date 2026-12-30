package mss.kanban.usersservice.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserProfileRequest(
        @NotBlank(message = "displayName must not be blank")
        @Size(max = 255, message = "displayName must be less than 255 characters")
        String displayName,

        @Size(max = 255, message = "fullName must be less than 255 characters")
        String fullName,

        String bio,

        @Size(max = 255, message = "jobTitle must be less than 255 characters")
        String jobTitle,

        @Size(max = 30, message = "phoneNumber must be less than 30 characters")
        String phoneNumber,

        @Size(max = 100, message = "timezone must be less than 100 characters")
        String timezone,

        @Size(max = 20, message = "locale must be less than 20 characters")
        String locale
) {
}
