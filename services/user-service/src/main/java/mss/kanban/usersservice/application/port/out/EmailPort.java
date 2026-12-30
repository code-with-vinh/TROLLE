package mss.kanban.usersservice.application.port.out;

/**
 * Outbound port for sending authentication-related emails.
 * Decouples the application layer from the concrete email infrastructure.
 */
public interface EmailPort {

    void sendVerificationEmail(String email, String rawToken);

    void sendResetPasswordEmail(String email, String rawToken);

    void sendChangeEmailVerificationEmail(String email, String rawToken);
}
