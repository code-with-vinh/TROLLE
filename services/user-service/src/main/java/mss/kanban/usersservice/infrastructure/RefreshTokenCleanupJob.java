package mss.kanban.usersservice.infrastructure;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mss.kanban.usersservice.config.AuthProperties;
import mss.kanban.usersservice.domain.repository.RefreshTokenRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "auth.cleanup", name = "enabled", havingValue = "true", matchIfMissing = true)
public class RefreshTokenCleanupJob {

    private final RefreshTokenRepository refreshTokenRepository;
    private final AuthProperties authProperties;

    @Scheduled(fixedDelayString = "#{@authProperties.cleanup.expiredRefreshTokenInterval.toMillis()}")
    public void deleteExpiredRefreshTokens() {
        OffsetDateTime now = OffsetDateTime.now();
        refreshTokenRepository.deleteAllByExpiresAtBefore(now);
        log.debug("Deleted expired refresh tokens before {}", now);
    }
}
