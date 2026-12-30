-- Backfills the Flyway migration for the audit_logs table introduced with the
-- per-user security audit log (#5), which shipped without one. Required because
-- the shared config sets spring.jpa.hibernate.ddl-auto=validate.
CREATE TABLE audit_logs (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    action VARCHAR(50) NOT NULL,
    detail VARCHAR(500),
    ip_address VARCHAR(64),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_audit_logs_action_not_blank CHECK (length(trim(action)) > 0)
);

CREATE INDEX idx_audit_user ON audit_logs(user_id, created_at);
