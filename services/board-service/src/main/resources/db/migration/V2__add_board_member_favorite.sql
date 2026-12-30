-- Backfills the Flyway migration for board_members.favorite introduced with the
-- per-user board star/favorite feature (#17), which shipped without one.
-- Required because the shared config sets spring.jpa.hibernate.ddl-auto=validate.
ALTER TABLE board_members ADD COLUMN favorite BOOLEAN NOT NULL DEFAULT FALSE;
