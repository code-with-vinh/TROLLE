package mss.kanban.usersservice.service;

import mss.kanban.usersservice.config.AuthProperties;
import mss.kanban.usersservice.api.exception.TooManyRequestsException;
import mss.kanban.usersservice.infrastructure.AuthRateLimiter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuthRateLimiterTests {

    private AuthRateLimiter authRateLimiter;

    @BeforeEach
    void setUp() {
        AuthProperties properties = new AuthProperties();
        properties.getRateLimit().getLogin().setMaxRequests(2);
        properties.getRateLimit().getLogin().setWindow(Duration.ofMinutes(1));
        properties.getRateLimit().getRefresh().setMaxRequests(2);
        properties.getRateLimit().getRefresh().setWindow(Duration.ofMinutes(1));
        properties.getRateLimit().setStaleEntryTtl(Duration.ofMinutes(1));
        authRateLimiter = new AuthRateLimiter(properties);
    }

    @Test
    void checkLoginThrowsWhenRateLimitExceeded() {
        authRateLimiter.checkLogin("127.0.0.1");
        authRateLimiter.checkLogin("127.0.0.1");

        assertThatThrownBy(() -> authRateLimiter.checkLogin("127.0.0.1"))
                .isInstanceOf(TooManyRequestsException.class)
                .hasMessage("Too many login attempts. Please try again later.");
    }

    @Test
    void checkRefreshThrowsWhenRateLimitExceeded() {
        authRateLimiter.checkRefresh("127.0.0.1");
        authRateLimiter.checkRefresh("127.0.0.1");

        assertThatThrownBy(() -> authRateLimiter.checkRefresh("127.0.0.1"))
                .isInstanceOf(TooManyRequestsException.class)
                .hasMessage("Too many token refresh attempts. Please try again later.");
    }
}
