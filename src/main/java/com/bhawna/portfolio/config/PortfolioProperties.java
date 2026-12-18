package com.bhawna.portfolio.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;
import java.util.List;

/** Type-safe binding of the {@code portfolio.*} settings in application.yml. */
@ConfigurationProperties("portfolio")
public record PortfolioProperties(Admin admin, Jwt jwt, Cors cors, Login login, @DefaultValue Seed seed) {

    public record Admin(String username, String password) {
    }

    public record Jwt(String secret, String issuer, Duration ttl) {
    }

    public record Cors(List<String> allowedOrigins) {
    }

    public record Login(int maxFailures, Duration lockout) {
    }

    /** Seeds the database from classpath:seed/ on first start (when no profile row exists). */
    public record Seed(@DefaultValue("true") boolean enabled) {
    }
}
