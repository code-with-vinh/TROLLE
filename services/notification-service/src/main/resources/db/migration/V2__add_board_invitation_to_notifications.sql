ALTER TABLE notifications DROP CONSTRAINT chk_notifications_type;
ALTER TABLE notifications ADD CONSTRAINT chk_notifications_type CHECK (type IN ('TASK_ASSIGNED', 'USER_MENTIONED', 'TASK_MOVED', 'TASK_CREATED', 'BOARD_INVITATION'));

ALTER TABLE notification_preferences DROP CONSTRAINT chk_notification_preferences_type;
ALTER TABLE notification_preferences ADD CONSTRAINT chk_notification_preferences_type CHECK (notif_type IN ('TASK_ASSIGNED', 'USER_MENTIONED', 'TASK_MOVED', 'TASK_CREATED', 'BOARD_INVITATION'));
