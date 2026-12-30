package mss.kanban.usersservice.application.port.out;

/**
 * Outbound port for generating and hashing opaque tokens
 * (refresh tokens, email-verification tokens, etc.).
 */
public interface TokenServicePort {

    String generateRawToken();

    String hashToken(String rawToken);
}
