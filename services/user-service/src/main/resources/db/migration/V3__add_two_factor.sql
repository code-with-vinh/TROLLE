CREATE TABLE two_factor_credentials (
    user_id VARCHAR(36) PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    secret VARCHAR(255) NOT NULL,
    is_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    confirmed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_two_factor_secret_not_blank CHECK (length(trim(secret)) > 0)
);

CREATE TRIGGER trg_two_factor_credentials_updated_at
    BEFORE UPDATE ON two_factor_credentials
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

CREATE TABLE two_factor_recovery_codes (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    code_hash VARCHAR(255) NOT NULL UNIQUE,
    used_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_two_factor_recovery_code_hash_not_blank CHECK (length(trim(code_hash)) > 0),
    CONSTRAINT chk_two_factor_recovery_used_after_created CHECK (used_at IS NULL OR used_at >= created_at)
);

CREATE INDEX idx_two_factor_recovery_user ON two_factor_recovery_codes(user_id) WHERE used_at IS NULL;
