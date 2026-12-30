package mss.kanban.tasksservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateCustomFieldRequest(
        @NotBlank String boardId,
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Pattern(regexp = "TEXT|NUMBER|DATE|DROPDOWN") String type,
        List<String> options,
        Boolean showOnCard
) {
}
