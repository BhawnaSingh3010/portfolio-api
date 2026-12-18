package com.bhawna.portfolio.auth;

import com.bhawna.portfolio.config.PortfolioProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;

/** Exchanges the admin username and password for a short-lived, stateless JWT (HS256). */
@RestController
public class AuthController {

    public record LoginRequest(@NotBlank @Size(max = 100) String username, @NotBlank @Size(max = 200) String password) {
    }

    public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
    }

    private final AdminSecrets secrets;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final LoginAttemptService attempts;
    private final PortfolioProperties.Jwt jwt;

    public AuthController(AdminSecrets secrets, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder,
                          LoginAttemptService attempts, PortfolioProperties properties) {
        this.secrets = secrets;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.attempts = attempts;
        this.jwt = properties.jwt();
    }

    @PostMapping("/api/v1/auth/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        String client = http.getRemoteAddr(); // the real client IP behind a proxy (server.forward-headers-strategy)
        attempts.checkAllowed(client);

        // Check both, always: a wrong username costs the same BCrypt time as a wrong password (no user enumeration).
        boolean userOk = MessageDigest.isEqual(
                request.username().getBytes(StandardCharsets.UTF_8), secrets.username().getBytes(StandardCharsets.UTF_8));
        boolean passwordOk = passwordEncoder.matches(request.password(), secrets.passwordHash());
        if (!(userOk && passwordOk)) {
            attempts.recordFailure(client);
            throw new BadCredentialsException("Invalid credentials");
        }
        attempts.reset(client);

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwt.issuer())
                .subject(secrets.username())
                .issuedAt(now)
                .expiresAt(now.plus(jwt.ttl()))
                .claim("scope", "admin")
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
        return new TokenResponse(token, "Bearer", jwt.ttl().toSeconds());
    }
}
