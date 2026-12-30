package mss.kanban.tasksservice.dto.response;

import java.util.List;

public record TaskCustomFieldValueResponse(
        String fieldId,
        String name,
        String type,
        List<String> options,
        boolean showOnCard,
        String value
) {
}
