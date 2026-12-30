package mss.kanban.boardsservices.domain.vo;

public enum Visibility {
    PRIVATE,
    LINK,
    PUBLIC;

    public static Visibility fromString(String value) {
        if (value == null || value.isBlank()) {
            return PRIVATE;
        }
        try {
            return valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid visibility: " + value + ". Allowed: PRIVATE, LINK, PUBLIC.");
        }
    }
}
