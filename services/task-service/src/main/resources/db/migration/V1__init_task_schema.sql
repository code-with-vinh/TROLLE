CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TABLE tasks (
                       id VARCHAR(36) PRIMARY KEY,

                       column_id VARCHAR(36) NOT NULL,
                       board_id VARCHAR(36) NOT NULL,

                       title VARCHAR(500) NOT NULL,
                       description TEXT,

    -- LexoRank format example: 0|a00000:
    -- Do NOT use default value here.
    -- Backend must calculate position when creating or moving task.
                       position VARCHAR(255) NOT NULL,

                       priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',

                       start_date TIMESTAMP WITH TIME ZONE,
                       due_date TIMESTAMP WITH TIME ZONE,

                       estimated_hours DECIMAL(6,2),
                       actual_hours DECIMAL(6,2),

                       assignee_id VARCHAR(36),
                       created_by VARCHAR(36) NOT NULL,

                       story_points SMALLINT,

                       is_blocked BOOLEAN NOT NULL DEFAULT FALSE,
                       blocked_reason TEXT,

                       deleted_at TIMESTAMP WITH TIME ZONE,

                       created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                       updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

                       CONSTRAINT chk_tasks_title_not_blank
                           CHECK (length(trim(title)) > 0),

                       CONSTRAINT chk_tasks_priority
                           CHECK (priority IN ('NONE', 'LOW', 'MEDIUM', 'HIGH', 'URGENT')),

                       CONSTRAINT chk_tasks_estimated_hours
                           CHECK (estimated_hours IS NULL OR estimated_hours >= 0),

                       CONSTRAINT chk_tasks_actual_hours
                           CHECK (actual_hours IS NULL OR actual_hours >= 0),

                       CONSTRAINT chk_tasks_story_points
                           CHECK (story_points IS NULL OR story_points >= 0),

                       CONSTRAINT chk_tasks_date_range
                           CHECK (
                               start_date IS NULL
                                   OR due_date IS NULL
                                   OR start_date <= due_date
                               ),

                       CONSTRAINT chk_tasks_blocked_reason
                           CHECK (
                               is_blocked = FALSE
                                   OR (blocked_reason IS NOT NULL AND length(trim(blocked_reason)) > 0)
                               ),

                       CONSTRAINT chk_tasks_position_format
                           CHECK (position ~ '^[0-2]\|[0-9a-z]+:$')
    );

CREATE TRIGGER trg_tasks_updated_at
    BEFORE UPDATE ON tasks
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();


-- Query tasks by board
CREATE INDEX idx_tasks_board_active
    ON tasks(board_id)
    WHERE deleted_at IS NULL;

-- Important index for Kanban column ordering with LexoRank.
-- Also prevents duplicate position in the same column.
CREATE UNIQUE INDEX uq_tasks_column_position_active
    ON tasks(column_id, position)
    WHERE deleted_at IS NULL;

-- Useful when loading all tasks in board grouped by column and ordered by position.
CREATE INDEX idx_tasks_board_column_position_active
    ON tasks(board_id, column_id, position)
    WHERE deleted_at IS NULL;

CREATE INDEX idx_tasks_assignee_active
    ON tasks(assignee_id)
    WHERE deleted_at IS NULL
  AND assignee_id IS NOT NULL;

CREATE INDEX idx_tasks_due_date_active
    ON tasks(due_date)
    WHERE deleted_at IS NULL
  AND due_date IS NOT NULL;


-- =========================================================
-- LABELS
-- =========================================================

CREATE TABLE labels (
                        id VARCHAR(36) PRIMARY KEY,

                        board_id VARCHAR(36) NOT NULL,

                        name VARCHAR(100) NOT NULL,
                        color VARCHAR(20) NOT NULL DEFAULT '#6c757d',

                        created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

                        CONSTRAINT chk_labels_name_not_blank
                            CHECK (length(trim(name)) > 0),

                        CONSTRAINT chk_labels_color_hex
                            CHECK (color ~ '^#[0-9A-Fa-f]{6}$')
    );

-- Case-insensitive unique label name per board.
-- Prevents Bug, bug, BUG from existing together in the same board.
CREATE UNIQUE INDEX uq_labels_board_lower_name
    ON labels(board_id, lower(name));

CREATE INDEX idx_labels_board
    ON labels(board_id);


-- =========================================================
-- TASK LABELS
-- =========================================================

CREATE TABLE task_labels (
                             task_id VARCHAR(36) NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
                             label_id VARCHAR(36) NOT NULL REFERENCES labels(id) ON DELETE CASCADE,

                             PRIMARY KEY (task_id, label_id)
);

CREATE INDEX idx_task_labels_label
    ON task_labels(label_id);


-- =========================================================
-- COMMENTS
-- =========================================================

CREATE TABLE comments (
                          id VARCHAR(36) PRIMARY KEY,

                          task_id VARCHAR(36) NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
                          parent_id VARCHAR(36) REFERENCES comments(id) ON DELETE SET NULL,

                          author_id VARCHAR(36) NOT NULL,
                          author_name VARCHAR(255) NOT NULL,
                          author_avatar VARCHAR(500),

                          content TEXT NOT NULL,

                          is_edited BOOLEAN NOT NULL DEFAULT FALSE,
                          deleted_at TIMESTAMP WITH TIME ZONE,

                          created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                          updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

                          CONSTRAINT chk_comments_content_not_blank
                              CHECK (length(trim(content)) > 0)
);

CREATE TRIGGER trg_comments_updated_at
    BEFORE UPDATE ON comments
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

CREATE INDEX idx_comments_task_created_active
    ON comments(task_id, created_at ASC)
    WHERE deleted_at IS NULL;

CREATE INDEX idx_comments_parent
    ON comments(parent_id)
    WHERE parent_id IS NOT NULL;


-- =========================================================
-- ATTACHMENTS
-- =========================================================

CREATE TABLE attachments (
                             id VARCHAR(36) PRIMARY KEY,

                             task_id VARCHAR(36) NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,

                             file_name VARCHAR(255) NOT NULL,
                             file_url VARCHAR(500) NOT NULL,
                             file_size BIGINT,

                             uploaded_by VARCHAR(36) NOT NULL,

                             created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                             updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

                             CONSTRAINT chk_attachments_file_name_not_blank
                                 CHECK (length(trim(file_name)) > 0),

                             CONSTRAINT chk_attachments_file_url_not_blank
                                 CHECK (length(trim(file_url)) > 0),

                             CONSTRAINT chk_attachments_file_size
                                 CHECK (file_size IS NULL OR file_size >= 0)
);

CREATE TRIGGER trg_attachments_updated_at
    BEFORE UPDATE ON attachments
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

CREATE INDEX idx_attachments_task
    ON attachments(task_id);


-- =========================================================
-- TASK CHECKLISTS
-- =========================================================

CREATE TABLE task_checklists (
                                 id VARCHAR(36) PRIMARY KEY,

                                 task_id VARCHAR(36) NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,

                                 title VARCHAR(500) NOT NULL,

                                 is_done BOOLEAN NOT NULL DEFAULT FALSE,

    -- Use INT instead of SMALLINT.
    -- Backend should assign values like 1000, 2000, 3000
    -- or calculate middle value when reordering.
                                 position INT NOT NULL,

                                 assignee_id VARCHAR(36),
                                 due_date TIMESTAMP WITH TIME ZONE,

                                 created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                                 updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

                                 CONSTRAINT chk_task_checklists_title_not_blank
                                     CHECK (length(trim(title)) > 0),

                                 CONSTRAINT chk_task_checklists_position
                                     CHECK (position >= 0)
);

CREATE TRIGGER trg_task_checklists_updated_at
    BEFORE UPDATE ON task_checklists
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

CREATE UNIQUE INDEX uq_task_checklists_task_position
    ON task_checklists(task_id, position);

CREATE INDEX idx_task_checklists_task
    ON task_checklists(task_id);


-- =========================================================
-- TASK WATCHERS
-- =========================================================

CREATE TABLE task_watchers (
                               task_id VARCHAR(36) NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
                               user_id VARCHAR(36) NOT NULL,

                               watched_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

                               PRIMARY KEY (task_id, user_id)
);

CREATE INDEX idx_task_watchers_user
    ON task_watchers(user_id);


-- =========================================================
-- TASK ACTIVITY LOG
-- =========================================================

CREATE TABLE task_activity_log (
                                   id VARCHAR(36) PRIMARY KEY,

                                   task_id VARCHAR(36) NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
                                   board_id VARCHAR(36) NOT NULL,

                                   actor_id VARCHAR(36) NOT NULL,
                                   actor_name VARCHAR(255) NOT NULL,

                                   action VARCHAR(100) NOT NULL,

                                   old_value JSONB,
                                   new_value JSONB,

                                   occurred_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

                                   CONSTRAINT chk_activity_action_not_blank
                                       CHECK (length(trim(action)) > 0),

                                   CONSTRAINT chk_activity_actor_name_not_blank
                                       CHECK (length(trim(actor_name)) > 0)
);

CREATE INDEX idx_activity_task
    ON task_activity_log(task_id, occurred_at DESC);

CREATE INDEX idx_activity_board
    ON task_activity_log(board_id, occurred_at DESC);

CREATE INDEX idx_activity_actor
    ON task_activity_log(actor_id, occurred_at DESC);
