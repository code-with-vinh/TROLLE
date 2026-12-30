-- =========================================================
-- AUTOMATION RULES (per board): trigger -> action
-- =========================================================

CREATE TABLE automation_rules (
    id VARCHAR(36) PRIMARY KEY,
    board_id VARCHAR(36) NOT NULL,
    name VARCHAR(150) NOT NULL,
    trigger_type VARCHAR(40) NOT NULL,
    action_type VARCHAR(40) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_automation_name_not_blank CHECK (length(trim(name)) > 0),
    CONSTRAINT chk_automation_trigger CHECK (trigger_type IN ('TASK_CREATED', 'TASK_MOVED_TO_DONE')),
    CONSTRAINT chk_automation_action CHECK (action_type IN ('ASSIGN_TO_CREATOR', 'COMPLETE_CHECKLIST'))
);

CREATE INDEX idx_automation_board ON automation_rules(board_id);

CREATE TRIGGER trg_automation_rules_updated_at
    BEFORE UPDATE ON automation_rules
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();
