package mss.kanban.usersservice.domain.vo;

public enum VerificationPurpose {
    REGISTER,
    RESET_PASSWORD,
    CHANGE_EMAIL;

    public String code() {
        return name();
    }
}
