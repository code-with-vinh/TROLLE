package mss.kanban.usersservice.domain.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
public class OAuthProvider {
    private String id;
    private String userId;
    private String provider;
    private String providerUserId;
    private OffsetDateTime createdAt;
}
