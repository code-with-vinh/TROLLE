package mss.kanban.notificationservice.domain.aggregate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
public class Notification {

    private String id;
    private String recipientId;
    private String actorId;
    private String actorName;
    private String type;
    private String title;
    private String message;
    private String refType;
    private String refId;
    private String refBoardId;
    private Map<String, Object> metadata;
    private boolean read = false;
    private OffsetDateTime readAt;
    private boolean emailSent = false;
    private OffsetDateTime emailSentAt;
    private OffsetDateTime createdAt;
    /** Optimistic-locking version carried round-trip so updates are not lost. */
    private long version;
    /** Idempotency key derived from the source event; null for rows created by hand. */
    private String dedupKey;

    public void markAsRead() {
        if (!this.read) {
            this.read = true;
            this.readAt = OffsetDateTime.now();
        }
    }

    public void markAsUnread() {
        this.read = false;
        this.readAt = null;
    }

    public void markEmailSent() {
        if (!this.emailSent) {
            this.emailSent = true;
            this.emailSentAt = OffsetDateTime.now();
        }
    }
}
