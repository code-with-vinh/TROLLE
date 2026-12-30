package mss.kanban.usersservice.domain.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * TOTP-based two-factor authentication credential for a user (one per user).
 * Created in a pending state on setup and flipped to enabled once the user
 * proves possession of the shared secret with a valid code.
 */
@Getter
@Setter
@NoArgsConstructor
public class TwoFactorCredential {

    private String userId;
    private String secret;
    private boolean enabled = false;
    private OffsetDateTime confirmedAt;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public static TwoFactorCredential pending(String userId, String secret) {
        TwoFactorCredential credential = new TwoFactorCredential();
        credential.setUserId(userId);
        credential.setSecret(secret);
        credential.setEnabled(false);
        return credential;
    }

    public void enable(OffsetDateTime when) {
        this.enabled = true;
        this.confirmedAt = when;
    }
}
