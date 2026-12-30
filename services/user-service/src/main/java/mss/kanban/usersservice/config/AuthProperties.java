package mss.kanban.usersservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "auth")
public class AuthProperties {

    private String appBaseUrl = "http://localhost:8080";
    private String frontendBaseUrl = "http://localhost:3000";

    private Token token = new Token();
    private RateLimit rateLimit = new RateLimit();
    private Cleanup cleanup = new Cleanup();

    @Getter
    @Setter
    public static class Token {
        private Duration emailVerificationTtl = Duration.ofHours(24);
        private Duration resetPasswordTtl = Duration.ofMinutes(15);
        private Duration refreshTokenTtl = Duration.ofDays(7);
        private Duration changeEmailTtl = Duration.ofHours(24);
    }

    @Getter
    @Setter
    public static class RateLimit {
        private Policy login = new Policy(5, Duration.ofMinutes(1));
        private Policy refresh = new Policy(20, Duration.ofMinutes(1));
        private Duration staleEntryTtl = Duration.ofMinutes(10);
    }

    @Getter
    @Setter
    public static class Cleanup {
        private boolean enabled = true;
        private Duration expiredRefreshTokenInterval = Duration.ofHours(6);
    }

    @Getter
    @Setter
    public static class Policy {
        private int maxRequests;
        private Duration window;

        public Policy() {
        }

        public Policy(int maxRequests, Duration window) {
            this.maxRequests = maxRequests;
            this.window = window;
        }
    }
}
