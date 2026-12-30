package mss.kanban.usersservice.application.usecase;

import mss.kanban.usersservice.application.dto.TwoFactorSetupResult;
import mss.kanban.usersservice.application.dto.TwoFactorStatusResult;

import java.util.List;

public interface TwoFactorUseCase {

    /** Current 2FA status for the user (enabled flag + confirmation time). */
    TwoFactorStatusResult status(String userId);

    /** Begin enrollment: generate a pending secret and return it with a QR code. */
    TwoFactorSetupResult setup(String userId);

    /** Confirm enrollment with a valid TOTP code; returns one-time recovery codes. */
    List<String> enable(String userId, String code);

    /** Disable 2FA after verifying a TOTP or recovery code; wipes secret and codes. */
    String disable(String userId, String code);

    /** Replace recovery codes after verifying a TOTP or recovery code. */
    List<String> regenerateRecoveryCodes(String userId, String code);

    /** Whether the user has 2FA fully enabled (used by the login flow). */
    boolean isEnabled(String userId);

    /** Verify a login challenge: true if 2FA is off, or the code/recovery is valid. */
    boolean verifyForLogin(String userId, String code);
}
