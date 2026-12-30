package mss.kanban.tasksservice.domain.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * A board-scoped automation rule: when {@code triggerType} fires, run {@code actionType}.
 */
@Getter
@Setter
@NoArgsConstructor
public class AutomationRule {
    private String id;
    private String boardId;
    private String name;
    private String triggerType;
    private String actionType;
    private boolean active = true;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
