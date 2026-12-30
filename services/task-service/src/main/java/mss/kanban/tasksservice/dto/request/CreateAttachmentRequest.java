package mss.kanban.tasksservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public record CreateAttachmentRequest(
        @NotBlank String fileName,
        @NotBlank String fileUrl,
        @PositiveOrZero Long fileSize
) {
}
