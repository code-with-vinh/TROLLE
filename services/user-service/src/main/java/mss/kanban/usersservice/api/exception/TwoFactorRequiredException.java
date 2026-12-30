package mss.kanban.usersservice.api.exception;

/**
 * Thrown during login when the account has 2FA enabled but no (or an invalid)
 * verification code was supplied. Surfaced as HTTP 428 so the client knows to
 * prompt for a TOTP / recovery code and retry, rather than treating it as a
 * credential failure.
 */
public class TwoFactorRequiredException extends RuntimeException {

    public TwoFactorRequiredException(String message) {
        super(message);
    }
}
