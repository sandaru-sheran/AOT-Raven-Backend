package com.aotr.security;

import com.aotr.config.WebSecurityProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;
import com.aotr.exception.CorrelationIdFilter;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RateLimitFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitFilter.class);
    private final WebSecurityProperties properties;
    private final Clock clock;
    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    public RateLimitFilter(WebSecurityProperties properties) {
        this(properties, Clock.systemUTC());
    }

    RateLimitFilter(WebSecurityProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();
        if (path.endsWith("/health")) {
            filterChain.doFilter(request, response);
            return;
        }
        int limit = path.startsWith("/api/v1/auth/")
                ? properties.getAuthenticationRequestsPerMinute()
                : properties.getRequestsPerMinute();
        String key = request.getRemoteAddr() + ":" + (path.startsWith("/api/v1/auth/")
                ? "auth" : "api");
        Instant now = clock.instant();
        Window window = windows.compute(key, (ignored, current) ->
                current == null || !current.expiresAt().isAfter(now)
                        ? new Window(1, now.plusSeconds(60))
                        : new Window(current.count() + 1, current.expiresAt()));
        if (window.count() > limit) {
            if (CorrelationIdFilter.isRegistration(request)) {
                log.warn("Registration rate limit rejected id={} count={} limit={}",
                        CorrelationIdFilter.currentId(request), window.count(), limit);
            }
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After",
                    Long.toString(Math.max(1, window.expiresAt().getEpochSecond() - now.getEpochSecond())));
            return;
        }
        if (CorrelationIdFilter.isRegistration(request)) {
            log.info("Registration rate limit passed id={} count={} limit={}",
                    CorrelationIdFilter.currentId(request), window.count(), limit);
        }
        filterChain.doFilter(request, response);
    }

    private record Window(int count, Instant expiresAt) {
    }
}
