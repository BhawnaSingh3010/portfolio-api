package com.bhawna.portfolio.auth;

import com.bhawna.portfolio.config.PortfolioProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Brute-force protection for the login endpoint: after N failures from one client IP inside the lockout window,
 * further attempts are rejected with 429 until the window ends. In-memory is enough for a single instance.
 */
@Service
public class LoginAttemptService {

    private static final int MAX_TRACKED_CLIENTS = 10_000;

    private final Map<String, Window> windows = new ConcurrentHashMap<>();
    private final int maxFailures;
    private final Duration lockout;
    private final Clock clock;

    @Autowired
    public LoginAttemptService(PortfolioProperties properties) {
        this(properties.login().maxFailures(), properties.login().lockout(), Clock.systemUTC());
    }

    LoginAttemptService(int maxFailures, Duration lockout, Clock clock) {
        this.maxFailures = maxFailures;
        this.lockout = lockout;
        this.clock = clock;
    }

    public void checkAllowed(String client) {
        Window window = windows.get(client);
        if (window == null) {
            return;
        }
        Instant now = clock.instant();
        Instant until = window.start().plus(lockout);
        if (!now.isBefore(until)) {
            windows.remove(client, window);
        } else if (window.failures() >= maxFailures) {
            throw new TooManyAttemptsException(Duration.between(now, until));
        }
    }

    public void recordFailure(String client) {
        Instant now = clock.instant();
        if (windows.size() >= MAX_TRACKED_CLIENTS) {
            windows.values().removeIf(w -> !now.isBefore(w.start().plus(lockout)));
        }
        windows.compute(client, (key, w) -> w == null || !now.isBefore(w.start().plus(lockout))
                ? new Window(1, now)
                : new Window(w.failures() + 1, w.start()));
    }

    public void reset(String client) {
        windows.remove(client);
    }

    private record Window(int failures, Instant start) {
    }
}
