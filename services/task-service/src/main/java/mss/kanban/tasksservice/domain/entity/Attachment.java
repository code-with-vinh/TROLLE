package mss.kanban.tasksservice.domain.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
public class Attachment {
    private String id;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private String taskId;
    private String fileName;
    private String fileUrl;
    private Long fileSize;
    private String uploadedBy;
}
