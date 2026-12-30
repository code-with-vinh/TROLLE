ALTER TABLE email_verifications
    ADD COLUMN target_email VARCHAR(255);

ALTER TABLE email_verifications
    ADD CONSTRAINT chk_email_verifications_target_email_format
    CHECK (
        target_email IS NULL
        OR target_email ~* '^[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}$'
    );
