package mss.kanban.tasksservice.dto.response;

import java.time.OffsetDateTime;

public record AttachmentResponse(
        String id,
        String taskId,
        String fileName,
        String fileUrl,
        Long fileSize,
        String uploadedBy,
        OffsetDateTime createdAt
) {
}
