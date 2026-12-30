package mss.kanban.usersservice.domain.aggregate;

import mss.kanban.usersservice.domain.entity.RefreshToken;

import java.time.OffsetDateTime;
import java.util.Collection;

public final class RefreshTokenRevocationPolicy {

    private RefreshTokenRevocationPolicy() {
    }

    public static void revokeAll(Collection<RefreshToken> refreshTokens, OffsetDateTime revokedAt) {
        refreshTokens.forEach(token -> token.setRevokedAt(revokedAt));
    }
}
