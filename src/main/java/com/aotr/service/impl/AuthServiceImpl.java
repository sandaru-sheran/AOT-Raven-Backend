package com.aotr.service.impl;

import com.aotr.config.JwtProperties;
import com.aotr.dto.request.LoginRequest;
import com.aotr.dto.request.RegisterRequest;
import com.aotr.dto.response.AuthResponse;
import com.aotr.dto.response.SessionResponse;
import com.aotr.entity.RefreshToken;
import com.aotr.entity.UserAccount;
import com.aotr.entity.UserAccountStatus;
import com.aotr.exception.AuthenticationFailureException;
import com.aotr.repository.RefreshTokenRepository;
import com.aotr.repository.UserAccountRepository;
import com.aotr.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class AuthServiceImpl implements AuthService {

    private static final int MAX_LOGIN_FAILURES = 5;
    private static final long THROTTLE_SECONDS = 900;

    private final UserAccountRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;
    private final Clock clock;
    private final Map<String, LoginFailures> failures = new ConcurrentHashMap<>();

    @Autowired
    public AuthServiceImpl(UserAccountRepository users, RefreshTokenRepository refreshTokens,
                           PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder,
                           JwtProperties jwtProperties) {
        this(users, refreshTokens, passwordEncoder, jwtEncoder, jwtProperties, Clock.systemUTC());
    }

    AuthServiceImpl(UserAccountRepository users, RefreshTokenRepository refreshTokens,
                    PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder,
                    JwtProperties jwtProperties, Clock clock) {
        this.users = users;
        this.refreshTokens = refreshTokens;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.jwtProperties = jwtProperties;
        this.clock = clock;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (users.existsByEmailIgnoreCase(email)) {
            throw new AuthenticationFailureException();
        }
        UserAccount user = users.save(new UserAccount(email, passwordEncoder.encode(request.password())));
        return issueSession(user);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        checkThrottle(email);
        UserAccount user = users.findByEmailIgnoreCase(email).orElse(null);
        if (user == null || user.getStatus() != UserAccountStatus.ACTIVE
                || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            recordFailure(email);
            throw new AuthenticationFailureException();
        }
        failures.remove(email);
        return issueSession(user);
    }

    @Override
    @Transactional
    public AuthResponse refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new AuthenticationFailureException();
        }
        Instant now = clock.instant();
        String hash = hash(refreshToken);
        RefreshToken current = refreshTokens
                .findByTokenHashAndRevokedAtIsNullAndExpiresAtAfter(hash, now)
                .orElseThrow(AuthenticationFailureException::new);
        if (current.getUserAccount().getStatus() != UserAccountStatus.ACTIVE) {
            throw new AuthenticationFailureException();
        }
        current.revoke(now);
        return issueSession(current.getUserAccount());
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }
        refreshTokens.findByTokenHashAndRevokedAtIsNullAndExpiresAtAfter(
                        hash(refreshToken), clock.instant())
                .ifPresent(token -> token.revoke(clock.instant()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SessionResponse> getSession(String userId) {
        return users.findById(UUID.fromString(userId))
                .filter(user -> user.getStatus() == UserAccountStatus.ACTIVE)
                .map(user -> new SessionResponse(
                        user.getId(),
                        user.getEmail(),
                        clock.instant().plus(jwtProperties.getAccessTokenTtl())
                ));
    }

    private AuthResponse issueSession(UserAccount user) {
        Instant now = clock.instant();
        Instant accessExpires = now.plus(jwtProperties.getAccessTokenTtl());
        String refreshValue = randomToken();
        refreshTokens.save(new RefreshToken(user, hash(refreshValue),
                now.plus(jwtProperties.getRefreshTokenTtl())));
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.getIssuer())
                .subject(user.getId().toString())
                .audience(java.util.List.of(jwtProperties.getAudience()))
                .issuedAt(now)
                .expiresAt(accessExpires)
                .id(UUID.randomUUID().toString())
                .claim("email", user.getEmail())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String access = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new AuthResponse(access, refreshValue, accessExpires);
    }

    private void checkThrottle(String email) {
        LoginFailures state = failures.get(email);
        if (state != null && state.expiresAt().isAfter(clock.instant())
                && state.count() >= MAX_LOGIN_FAILURES) {
            throw new AuthenticationFailureException();
        }
    }

    private void recordFailure(String email) {
        Instant expiry = clock.instant().plusSeconds(THROTTLE_SECONDS);
        failures.compute(email, (key, previous) -> previous == null
                || previous.expiresAt().isBefore(clock.instant())
                ? new LoginFailures(1, expiry)
                : new LoginFailures(previous.count() + 1, previous.expiresAt()));
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private static String randomToken() {
        byte[] value = new byte[32];
        ThreadLocalRandom.current().nextBytes(value);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value);
    }

    private static String hash(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("Required hashing algorithm unavailable", exception);
        }
    }

    private record LoginFailures(int count, Instant expiresAt) {
    }
}
