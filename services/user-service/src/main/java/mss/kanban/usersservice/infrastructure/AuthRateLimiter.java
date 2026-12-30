package mss.kanban.usersservice.infrastructure;

import mss.kanban.usersservice.config.AuthProperties;
import mss.kanban.usersservice.api.exception.TooManyRequestsException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthRateLimiter {

    private static final String LOGIN_LIMIT_MESSAGE = "Too many login attempts. Please try again later.";
    private static final String REFRESH_LIMIT_MESSAGE = "Too many token refresh attempts. Please try again later.";

    private final AuthProperties authProperties;
    private final Map<String, WindowCounter> windows = new ConcurrentHashMap<>();

    public AuthRateLimiter(AuthProperties authProperties) {
        this.authProperties = authProperties;
    }

    public void checkLogin(String clientKey) {
        enforceLimit("login", normalizeClientKey(clientKey), authProperties.getRateLimit().getLogin(), LOGIN_LIMIT_MESSAGE);
    }

    public void checkRefresh(String clientKey) {
        enforceLimit("refresh", normalizeClientKey(clientKey), authProperties.getRateLimit().getRefresh(), REFRESH_LIMIT_MESSAGE);
    }

    @Scheduled(fixedDelayString = "#{@authProperties.rateLimit.staleEntryTtl.toMillis()}")
    void evictStaleEntries() {
        long now = System.currentTimeMillis();
        long staleThreshold = now - authProperties.getRateLimit().getStaleEntryTtl().toMillis();
        Iterator<Map.Entry<String, WindowCounter>> iterator = windows.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, WindowCounter> entry = iterator.next();
            if (entry.getValue().isStale(staleThreshold)) {
                iterator.remove();
            }
        }
    }

    private void enforceLimit(String action, String clientKey, AuthProperties.Policy policy, String message) {
        String bucketKey = action + ":" + clientKey;
        WindowCounter counter = windows.computeIfAbsent(bucketKey, ignored -> new WindowCounter());
        if (!counter.tryAcquire(policy.getMaxRequests(), policy.getWindow())) {
            throw new TooManyRequestsException(message);
        }
    }

    private String normalizeClientKey(String clientKey) {
        return StringUtils.hasText(clientKey) ? clientKey.trim() : "anonymous";
    }

    private static final class WindowCounter {
        private final ArrayDeque<Long> hits = new ArrayDeque<>();
        private long lastSeenAt = System.currentTimeMillis();

        synchronized boolean tryAcquire(int maxRequests, Duration window) {
            long now = System.currentTimeMillis();
            long threshold = now - window.toMillis();
            prune(threshold);
            if (hits.size() >= maxRequests) {
                lastSeenAt = now;
                return false;
            }
            hits.addLast(now);
            lastSeenAt = now;
            return true;
        }

        synchronized boolean isStale(long staleThreshold) {
            prune(staleThreshold);
            return hits.isEmpty() && lastSeenAt < staleThreshold;
        }

        private void prune(long threshold) {
            while (!hits.isEmpty() && hits.peekFirst() < threshold) {
                hits.removeFirst();
            }
        }
    }
}
