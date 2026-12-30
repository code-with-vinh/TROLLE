package mss.kanban.usersservice.domain.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.net.InetAddress;
import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
public class RefreshToken {
    private String id;
    private String userId;
    private String tokenHash;
    private String deviceInfo;
    private InetAddress ipAddress;
    private OffsetDateTime expiresAt;
    private OffsetDateTime revokedAt;
    private OffsetDateTime createdAt;
}
