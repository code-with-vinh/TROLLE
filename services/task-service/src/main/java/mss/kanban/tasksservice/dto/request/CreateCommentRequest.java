package mss.kanban.tasksservice.dto.request;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record CreateCommentRequest(
        @NotBlank String content,
        String parentId,
        String authorName,
        String authorAvatar,
        List<MentionRequest> mentions
) {
}
