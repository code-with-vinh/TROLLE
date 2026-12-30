-- Optimistic locking: the delivery flow saves a notification twice (in-app, then
-- again after the email is sent), which can race with the user marking it read.
ALTER TABLE notifications ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- Idempotency: RabbitMQ delivers at-least-once, so a redelivered event must not
-- create a second notification. The key is derived from the source event, and the
-- index is partial so rows created before this migration (NULL) never collide.
ALTER TABLE notifications ADD COLUMN dedup_key VARCHAR(255);

CREATE UNIQUE INDEX uq_notifications_dedup_key
    ON notifications (dedup_key)
    WHERE dedup_key IS NOT NULL;
