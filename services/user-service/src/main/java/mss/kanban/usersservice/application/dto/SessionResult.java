package mss.kanban.usersservice.application.dto;

import mss.kanban.usersservice.domain.entity.RefreshToken;

import java.time.OffsetDateTime;

/** A single active login session, derived from a non-revoked, non-expired refresh token. */
public record SessionResult(
        String id,
        String deviceInfo,
        String ipAddress,
        OffsetDateTime createdAt,
        OffsetDateTime expiresAt
) {
    public static SessionResult from(RefreshToken token) {
        return new SessionResult(
                token.getId(),
                token.getDeviceInfo(),
                token.getIpAddress() == null ? null : token.getIpAddress().getHostAddress(),
                token.getCreatedAt(),
                token.getExpiresAt()
        );
    }
}
