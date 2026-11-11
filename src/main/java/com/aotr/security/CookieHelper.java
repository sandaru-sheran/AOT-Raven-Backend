package com.aotr.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

/**
 * Utility methods for creating and removing secure {@code HttpOnly} cookies.
 */
public final class CookieHelper {

    private static final String ACCESS_COOKIE_NAME = "aotr_access_token";
    private static final String REFRESH_COOKIE_NAME = "aotr_refresh_token";
    private static final String PATH = "/";
    private static final String SAME_SITE = "Strict";

    private CookieHelper() {
    }

    /**
     * Write the access token as an {@code HttpOnly}, {@code Secure}, {@code SameSite=Strict} cookie.
     */
    public static void setAccessTokenCookie(HttpServletResponse response, String token, Instant expiresAt) {
        Duration age = Duration.between(Instant.now(), expiresAt);
        int maxAge = Math.max(0, (int) age.getSeconds());

        Cookie cookie = new Cookie(ACCESS_COOKIE_NAME, token);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath(PATH);
        cookie.setMaxAge(maxAge);
        response.addHeader("Set-Cookie",
                String.format("%s=%s; Max-Age=%d; Path=%s; Secure; HttpOnly; SameSite=%s",
                        ACCESS_COOKIE_NAME, token, maxAge, PATH, SAME_SITE));
    }

    /**
     * Write the refresh token as an {@code HttpOnly}, {@code Secure}, {@code SameSite=Strict} cookie.
     */
    public static void setRefreshTokenCookie(HttpServletResponse response, String token, Duration ttl) {
        int maxAge = (int) ttl.getSeconds();

        Cookie cookie = new Cookie(REFRESH_COOKIE_NAME, token);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath(PATH);
        cookie.setMaxAge(maxAge);
        response.addHeader("Set-Cookie",
                String.format("%s=%s; Max-Age=%d; Path=%s; Secure; HttpOnly; SameSite=%s",
                        REFRESH_COOKIE_NAME, token, maxAge, PATH, SAME_SITE));
    }

    /**
     * Read the refresh token value from the request cookies.
     * Returns empty if the cookie is not present.
     */
    public static Optional<String> getRefreshToken(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return Optional.empty();
        }
        for (Cookie cookie : cookies) {
            if (REFRESH_COOKIE_NAME.equals(cookie.getName())) {
                return Optional.ofNullable(cookie.getValue());
            }
        }
        return Optional.empty();
    }

    /**
     * Invalidate both access and refresh cookies by setting {@code Max-Age=0}.
     */
    public static void removeCookies(HttpServletResponse response) {
        for (String name : java.util.List.of(ACCESS_COOKIE_NAME, REFRESH_COOKIE_NAME)) {
            Cookie cookie = new Cookie(name, null);
            cookie.setHttpOnly(true);
            cookie.setSecure(true);
            cookie.setPath(PATH);
            cookie.setMaxAge(0);
            response.addHeader("Set-Cookie",
                    String.format("%s=; Max-Age=0; Path=%s; Secure; HttpOnly; SameSite=%s",
                            name, PATH, SAME_SITE));
        }
    }
}
