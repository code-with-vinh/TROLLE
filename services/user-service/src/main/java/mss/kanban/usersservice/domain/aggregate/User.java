package mss.kanban.usersservice.domain.aggregate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mss.kanban.usersservice.domain.vo.UserRole;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
public class User {

    private String id;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private String email;
    private String passwordHash;
    private String role = UserRole.MEMBER.name();
    private boolean active = true;
    private boolean emailVerified = false;
    private OffsetDateTime lastLoginAt;
    private OffsetDateTime deletedAt;

    // ── Factory Method ──

    public static User register(String email, String passwordHash) {
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordHash);
        user.setRole(UserRole.MEMBER.name());
        user.setActive(true);
        user.setEmailVerified(false);
        return user;
    }

    public static User createFromSocial(String email, String displayName) {
        User user = new User();
        user.setEmail(email);
        // Social accounts have no password. Must be null, not "": the users table has a
        // CHECK (password_hash IS NULL OR length(trim(password_hash)) > 0) constraint, and
        // password login already rejects users without a hash.
        user.setPasswordHash(null);
        user.setRole(UserRole.MEMBER.name());
        user.setActive(true);
        user.setEmailVerified(true); // OAuth2 verified
        return user;
    }

    // ── Domain Behavior ──

    public void verifyEmail() {
        if (!this.active) {
            throw new IllegalArgumentException("User account is inactive.");
        }
        this.emailVerified = true;
    }

    public void changeEmail(String newEmail) {
        this.email = newEmail;
        this.emailVerified = true;
    }

    public void changePassword(String newPasswordHash) {
        this.passwordHash = newPasswordHash;
    }

    public void recordLogin(OffsetDateTime when) {
        this.lastLoginAt = when;
    }

    public void deactivate(OffsetDateTime when) {
        this.active = false;
        this.deletedAt = when;
    }

    public boolean canAuthenticate() {
        return this.active && this.emailVerified && this.deletedAt == null;
    }
}
