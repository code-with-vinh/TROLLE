package mss.kanban.usersservice.domain.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * A single-use recovery code that lets a user pass the 2FA challenge when they
 * lose access to their authenticator app. Stored hashed; never persisted raw.
 */
@Getter
@Setter
@NoArgsConstructor
public class TwoFactorRecoveryCode {

    private String id;
    private String userId;
    private String codeHash;
    private OffsetDateTime usedAt;
    private OffsetDateTime createdAt;

    public static TwoFactorRecoveryCode of(String userId, String codeHash) {
        TwoFactorRecoveryCode code = new TwoFactorRecoveryCode();
        code.setUserId(userId);
        code.setCodeHash(codeHash);
        return code;
    }
}
