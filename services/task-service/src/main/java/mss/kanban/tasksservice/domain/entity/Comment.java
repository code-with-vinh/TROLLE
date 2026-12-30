package mss.kanban.tasksservice.domain.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
public class Comment {
    private String id;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private String taskId;
    private String parentId;
    private String authorId;
    private String authorName;
    private String authorAvatar;
    private String content;
    private boolean edited = false;
    private OffsetDateTime deletedAt;
}
