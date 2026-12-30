package mss.kanban.tasksservice.dto.response;

import java.time.OffsetDateTime;
import java.util.List;

public record CommentResponse(
        String id,
        String taskId,
        String parentId,
        String authorId,
        String authorName,
        String authorAvatar,
        String content,
        boolean edited,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        List<CommentResponse> replies
) {
}
