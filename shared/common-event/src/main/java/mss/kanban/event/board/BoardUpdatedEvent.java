package mss.kanban.event.board;

import java.time.OffsetDateTime;

public record BoardUpdatedEvent(
    String boardId,
    String updatedBy,
    String changeType,   // "COLUMN_MOVED", "COLUMN_CREATED", "BOARD_UPDATED"
    OffsetDateTime occurredAt
) {}
