package mss.kanban.usersservice.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @Email
        @Size(max = 255)
        String email,

        @Size(max = 255)
        String passwordHash,

        @Pattern(regexp = "ADMIN|MEMBER", message = "role must be ADMIN or MEMBER")
        String role,

        Boolean active,

        Boolean emailVerified
) {
}
