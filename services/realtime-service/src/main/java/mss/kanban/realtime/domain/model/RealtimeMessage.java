package mss.kanban.realtime.domain.model;

import java.time.LocalDateTime;

public record RealtimeMessage(
        RealtimeEventType type,
        String boardId,
        String targetUserId,
        Object payload,
        LocalDateTime occurredAt
) {
}
