package mss.kanban.boardsservices.domain.vo;

public enum BackgroundType {
    COLOR,
    IMAGE;

    public static BackgroundType fromString(String value) {
        if (value == null || value.isBlank()) {
            return COLOR;
        }
        try {
            return valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid background type: " + value + ". Allowed: COLOR, IMAGE.");
        }
    }
}
