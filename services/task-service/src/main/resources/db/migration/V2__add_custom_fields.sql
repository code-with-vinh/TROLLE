-- =========================================================
-- CUSTOM FIELD DEFINITIONS (per board)
-- =========================================================

CREATE TABLE custom_field_definitions (
    id VARCHAR(36) PRIMARY KEY,
    board_id VARCHAR(36) NOT NULL,
    name VARCHAR(100) NOT NULL,
    field_type VARCHAR(20) NOT NULL,
    -- JSON array of choices, only meaningful for DROPDOWN fields.
    options TEXT,
    show_on_card BOOLEAN NOT NULL DEFAULT FALSE,
    position INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_cfd_name_not_blank CHECK (length(trim(name)) > 0),
    CONSTRAINT chk_cfd_type CHECK (field_type IN ('TEXT', 'NUMBER', 'DATE', 'DROPDOWN')),
    CONSTRAINT chk_cfd_position CHECK (position >= 0)
);

CREATE INDEX idx_cfd_board ON custom_field_definitions(board_id);

-- Case-insensitive unique field name per board.
CREATE UNIQUE INDEX uq_cfd_board_lower_name ON custom_field_definitions(board_id, lower(name));

CREATE TRIGGER trg_cfd_updated_at
    BEFORE UPDATE ON custom_field_definitions
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

-- =========================================================
-- TASK CUSTOM FIELD VALUES (per task + field)
-- =========================================================

CREATE TABLE task_custom_field_values (
    task_id VARCHAR(36) NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    field_id VARCHAR(36) NOT NULL REFERENCES custom_field_definitions(id) ON DELETE CASCADE,
    value TEXT,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    PRIMARY KEY (task_id, field_id)
);

CREATE INDEX idx_tcfv_field ON task_custom_field_values(field_id);

CREATE TRIGGER trg_tcfv_updated_at
    BEFORE UPDATE ON task_custom_field_values
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();
