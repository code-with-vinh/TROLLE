package mss.kanban.boardsservices.domain.vo;

public enum InvitationStatus {
    PENDING,
    ACCEPTED,
    DECLINED,
    EXPIRED;

    public static InvitationStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            return PENDING;
        }
        try {
            return valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid invitation status: " + value);
        }
    }
}
