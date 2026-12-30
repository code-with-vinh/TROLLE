package mss.kanban.boardsservices.domain.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
public class KanbanColumn {

    private String id;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private String boardId;
    private String title;
    private String position;
    private String color;
    private Integer wipLimit;
    private boolean doneColumn = false;

    // ── Factory Method ──

    public static KanbanColumn create(String boardId, String title, String position,
                                      String color, Integer wipLimit, boolean doneColumn) {
        KanbanColumn column = new KanbanColumn();
        column.setBoardId(boardId);
        column.setTitle(title.trim());
        column.setPosition(position);
        column.setColor(color);
        column.setWipLimit(wipLimit);
        column.setDoneColumn(doneColumn);
        return column;
    }

    // ── Domain Behavior ──

    public void updateDetails(String title, String color, Integer wipLimit, Boolean doneColumn) {
        if (title != null && !title.isBlank()) {
            this.title = title.trim();
        }
        if (color != null) {
            this.color = color;
        }
        if (wipLimit != null) {
            this.wipLimit = wipLimit;
        }
        if (doneColumn != null) {
            this.doneColumn = doneColumn;
        }
    }

    public void moveTo(String newPosition) {
        this.position = newPosition;
    }
}
