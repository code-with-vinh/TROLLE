package mss.kanban.tasksservice.domain.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
public class Label {
    private String id;
    private String boardId;
    private String name;
    private String color = "#6c757d";
    private OffsetDateTime createdAt;
}
