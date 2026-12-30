CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TABLE boards (
    id VARCHAR(36) PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    board_code VARCHAR(6),
    visibility VARCHAR(20) NOT NULL DEFAULT 'PRIVATE',
    owner_id VARCHAR(36) NOT NULL,
    background_type VARCHAR(20) DEFAULT 'COLOR',
    background_value VARCHAR(500),
    default_assignee_id VARCHAR(36),
    is_archived BOOLEAN NOT NULL DEFAULT FALSE,
    archived_at TIMESTAMP WITH TIME ZONE,
    archived_by VARCHAR(36),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_boards_title_not_blank CHECK (length(trim(title)) > 0),
    CONSTRAINT chk_boards_code_format CHECK (board_code IS NULL OR board_code ~ '^[A-Z0-9]{6}$'),
    CONSTRAINT chk_boards_visibility CHECK (visibility IN ('PRIVATE', 'LINK', 'PUBLIC')),
    CONSTRAINT chk_boards_background_type CHECK (background_type IS NULL OR background_type IN ('COLOR', 'IMAGE', 'GRADIENT')),
    CONSTRAINT chk_boards_archive_pair CHECK (
        (is_archived = FALSE AND archived_at IS NULL AND archived_by IS NULL)
        OR (is_archived = TRUE AND archived_at IS NOT NULL)
    )
);

CREATE UNIQUE INDEX idx_boards_code ON boards(board_code) WHERE board_code IS NOT NULL;
CREATE INDEX idx_boards_owner ON boards(owner_id) WHERE is_archived = FALSE;
CREATE INDEX idx_boards_visibility ON boards(visibility) WHERE is_archived = FALSE;

CREATE TRIGGER trg_boards_updated_at
    BEFORE UPDATE ON boards
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

CREATE TABLE board_members (
    id VARCHAR(36) PRIMARY KEY,
    board_id VARCHAR(36) NOT NULL REFERENCES boards(id) ON DELETE CASCADE,
    user_id VARCHAR(36) NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'MEMBER',
    join_method VARCHAR(20) NOT NULL DEFAULT 'INVITED',
    invited_by VARCHAR(36),
    joined_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_board_members UNIQUE (board_id, user_id),
    CONSTRAINT chk_board_members_role CHECK (role IN ('OWNER', 'ADMIN', 'MEMBER')),
    CONSTRAINT chk_board_members_join_method CHECK (join_method IN ('INVITED', 'CODE', 'OWNER')),
    CONSTRAINT chk_board_members_owner_consistency CHECK (
        (role = 'OWNER' AND join_method = 'OWNER')
        OR role <> 'OWNER'
    ),
    CONSTRAINT chk_board_members_invited_by CHECK (
        join_method <> 'INVITED'
        OR invited_by IS NOT NULL
    )
);

CREATE INDEX idx_board_members_user ON board_members(user_id);
CREATE INDEX idx_board_members_board ON board_members(board_id);

CREATE TABLE board_invitations (
    id VARCHAR(36) PRIMARY KEY,
    board_id VARCHAR(36) NOT NULL REFERENCES boards(id) ON DELETE CASCADE,
    email VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'MEMBER',
    token_hash VARCHAR(255) NOT NULL UNIQUE,
    invited_by VARCHAR(36) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    responded_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_invitations_email_not_blank CHECK (length(trim(email)) > 0),
    CONSTRAINT chk_invitations_email_format CHECK (email ~* '^[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}$'),
    CONSTRAINT chk_invitations_role CHECK (role IN ('ADMIN', 'MEMBER')),
    CONSTRAINT chk_invitations_token_not_blank CHECK (length(trim(token_hash)) > 0),
    CONSTRAINT chk_invitations_status CHECK (status IN ('PENDING', 'ACCEPTED', 'DECLINED', 'EXPIRED')),
    CONSTRAINT chk_invitations_expires_after_created CHECK (expires_at > created_at),
    CONSTRAINT chk_invitations_response_consistency CHECK (
        (status IN ('PENDING', 'EXPIRED') AND responded_at IS NULL)
        OR (status IN ('ACCEPTED', 'DECLINED') AND responded_at IS NOT NULL)
    )
);

CREATE INDEX idx_invitations_email ON board_invitations(lower(email), status);
CREATE INDEX idx_invitations_board ON board_invitations(board_id, status);

CREATE TABLE columns (
    id VARCHAR(36) PRIMARY KEY,
    board_id VARCHAR(36) NOT NULL REFERENCES boards(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    position VARCHAR(255) NOT NULL,
    color VARCHAR(20),
    wip_limit INT CHECK (wip_limit > 0),
    is_done_column BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_columns_board_position UNIQUE(board_id, position),
    CONSTRAINT chk_columns_title_not_blank CHECK (length(trim(title)) > 0),
    CONSTRAINT chk_columns_position_not_blank CHECK (length(trim(position)) > 0),
    CONSTRAINT chk_columns_color_hex CHECK (color IS NULL OR color ~ '^#[0-9A-Fa-f]{6}$')
);

CREATE TRIGGER trg_columns_updated_at
    BEFORE UPDATE ON columns
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();
