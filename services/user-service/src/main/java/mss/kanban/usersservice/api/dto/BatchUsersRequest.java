package mss.kanban.usersservice.api.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BatchUsersRequest(
        @NotEmpty
        @Size(max = 200)
        List<String> userIds
) {
}
