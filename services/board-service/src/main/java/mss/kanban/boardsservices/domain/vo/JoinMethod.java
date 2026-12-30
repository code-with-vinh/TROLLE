package mss.kanban.boardsservices.domain.vo;

public enum JoinMethod {
    OWNER,
    INVITED,
    CODE;

    public static JoinMethod fromString(String value) {
        if (value == null || value.isBlank()) {
            return INVITED;
        }
        try {
            return valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid join method: " + value);
        }
    }
}
