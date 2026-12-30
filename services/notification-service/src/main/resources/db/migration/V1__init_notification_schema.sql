CREATE TABLE notifications (
    id VARCHAR(36) PRIMARY KEY,
    recipient_id VARCHAR(36) NOT NULL,
    actor_id VARCHAR(36),
    actor_name VARCHAR(255),
    type VARCHAR(100) NOT NULL,
    title VARCHAR(500) NOT NULL,
    message TEXT,
    ref_type VARCHAR(50),
    ref_id VARCHAR(36),
    ref_board_id VARCHAR(36),
    metadata JSONB,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    read_at TIMESTAMP WITH TIME ZONE,
    email_sent BOOLEAN NOT NULL DEFAULT FALSE,
    email_sent_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_notifications_type CHECK (type IN ('TASK_ASSIGNED', 'USER_MENTIONED', 'TASK_MOVED', 'TASK_CREATED')),
    CONSTRAINT chk_notifications_title_not_blank CHECK (length(trim(title)) > 0),
    CONSTRAINT chk_notifications_ref_type CHECK (ref_type IS NULL OR ref_type IN ('TASK', 'BOARD', 'COMMENT')),
    CONSTRAINT chk_notifications_ref_pair CHECK (
        (ref_type IS NULL AND ref_id IS NULL)
        OR (ref_type IS NOT NULL AND ref_id IS NOT NULL)
    ),
    CONSTRAINT chk_notifications_read_consistency CHECK (
        (is_read = FALSE AND read_at IS NULL)
        OR (is_read = TRUE AND read_at IS NOT NULL)
    ),
    CONSTRAINT chk_notifications_email_consistency CHECK (
        (email_sent = FALSE AND email_sent_at IS NULL)
        OR (email_sent = TRUE AND email_sent_at IS NOT NULL)
    )
);

CREATE INDEX idx_notifs_recipient ON notifications(recipient_id, is_read, created_at DESC);
CREATE INDEX idx_notifs_ref ON notifications(ref_type, ref_id);
CREATE INDEX idx_notifs_board_created ON notifications(ref_board_id, created_at DESC) WHERE ref_board_id IS NOT NULL;

CREATE TABLE notification_preferences (
    user_id VARCHAR(36) NOT NULL,
    notif_type VARCHAR(100) NOT NULL,
    in_app_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    email_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    push_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (user_id, notif_type),
    CONSTRAINT chk_notification_preferences_type CHECK (notif_type IN ('TASK_ASSIGNED', 'USER_MENTIONED', 'TASK_MOVED', 'TASK_CREATED'))
);


