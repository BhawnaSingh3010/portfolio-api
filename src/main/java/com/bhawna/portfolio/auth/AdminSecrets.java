package com.bhawna.portfolio.auth;

import com.bhawna.portfolio.config.PortfolioProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Resolves the admin password and the JWT signing key from the environment. Outside the "dev" profile both are
 * required and the app refuses to start without them (fail fast instead of running with a guessable default).
 * Only the BCrypt hash of the password is kept in memory.
 */
@Component
public class AdminSecrets {

    private static final Logger log = LoggerFactory.getLogger(AdminSecrets.class);
    private static final int MIN_PASSWORD_LENGTH = 12;
    private static final int MIN_SECRET_BYTES = 32; // HS256 needs a key of at least 256 bits

    private final String username;
    private final String passwordHash;
    private final SecretKey jwtKey;

    public AdminSecrets(PortfolioProperties properties, Environment environment, PasswordEncoder passwordEncoder) {
        boolean dev = environment.matchesProfiles("dev");

        this.username = properties.admin().username();
        String password = properties.admin().password();
        if (isBlank(password)) {
            requireDev(dev, "ADMIN_PASSWORD");
            password = randomToken(18);
            log.warn("ADMIN_PASSWORD is not set. Generated a password for this dev run only: {}", password);
        } else if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalStateException("ADMIN_PASSWORD must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
        this.passwordHash = passwordEncoder.encode(password);

        String secret = properties.jwt().secret();
        if (isBlank(secret)) {
            requireDev(dev, "JWT_SECRET");
            secret = randomToken(48);
        }
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < MIN_SECRET_BYTES) {
            throw new IllegalStateException("JWT_SECRET must be at least " + MIN_SECRET_BYTES + " bytes long.");
        }
        this.jwtKey = new SecretKeySpec(keyBytes, "HmacSHA256");
    }

    public String username() {
        return username;
    }

    public String passwordHash() {
        return passwordHash;
    }

    public SecretKey jwtKey() {
        return jwtKey;
    }

    private static void requireDev(boolean dev, String variable) {
        if (!dev) {
            throw new IllegalStateException(variable + " must be set (only the dev profile may run without it).");
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static String randomToken(int bytes) {
        byte[] buffer = new byte[bytes];
        new SecureRandom().nextBytes(buffer);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(buffer);
    }
}
