package mss.kanban.usersservice.domain.vo;

public enum UserRole {
    MEMBER,
    ADMIN;

    public static UserRole fromString(String value) {
        if (value == null || value.isBlank()) {
            return MEMBER;
        }
        try {
            return valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid user role: " + value + ". Allowed: MEMBER, ADMIN.");
        }
    }
}
