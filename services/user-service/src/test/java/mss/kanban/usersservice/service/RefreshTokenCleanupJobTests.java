package mss.kanban.usersservice.service;

import mss.kanban.usersservice.config.AuthProperties;
import mss.kanban.usersservice.domain.repository.RefreshTokenRepository;
import mss.kanban.usersservice.infrastructure.RefreshTokenCleanupJob;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class RefreshTokenCleanupJobTests {

    @Test
    void deleteExpiredRefreshTokensCallsRepositoryCleanup() {
        RefreshTokenRepository repository = mock(RefreshTokenRepository.class);
        RefreshTokenCleanupJob job = new RefreshTokenCleanupJob(repository, new AuthProperties());

        job.deleteExpiredRefreshTokens();

        verify(repository).deleteAllByExpiresAtBefore(any(OffsetDateTime.class));
    }
}
