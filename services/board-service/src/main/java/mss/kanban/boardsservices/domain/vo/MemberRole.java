package mss.kanban.boardsservices.domain.vo;

public enum MemberRole {
    OWNER,
    ADMIN,
    MEMBER;

    public boolean isAdmin() {
        return this == OWNER || this == ADMIN;
    }

    public boolean isOwner() {
        return this == OWNER;
    }

    public static MemberRole fromString(String value) {
        if (value == null || value.isBlank()) {
            return MEMBER;
        }
        try {
            return valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid role: " + value + ". Allowed: OWNER, ADMIN, MEMBER.");
        }
    }
}
