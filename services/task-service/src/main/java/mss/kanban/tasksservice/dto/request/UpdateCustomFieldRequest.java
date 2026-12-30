package mss.kanban.tasksservice.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateCustomFieldRequest(
        @Size(max = 100) String name,
        @Pattern(regexp = "TEXT|NUMBER|DATE|DROPDOWN") String type,
        List<String> options,
        Boolean showOnCard
) {
}
