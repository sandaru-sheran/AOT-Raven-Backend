package com.aotr.controller;

import com.aotr.config.JwtProperties;
import com.aotr.dto.request.LoginRequest;
import com.aotr.dto.request.RegisterRequest;
import com.aotr.dto.response.AuthResponse;
import com.aotr.dto.response.SessionResponse;
import com.aotr.exception.CorrelationIdFilter;
import com.aotr.security.CookieHelper;
import com.aotr.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;
    private final JwtProperties jwtProperties;

    public AuthController(AuthService authService, JwtProperties jwtProperties) {
        this.authService = authService;
        this.jwtProperties = jwtProperties;
    }

    @PostMapping("/register")
    ResponseEntity<Void> register(@Valid @RequestBody RegisterRequest request,
                                  HttpServletRequest httpRequest,
                                  HttpServletResponse httpResponse) {
        log.info("Registration reached controller id={}", CorrelationIdFilter.currentId(httpRequest));
        AuthResponse response = authService.register(request);
        setAuthCookies(httpResponse, response);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    ResponseEntity<Void> login(@Valid @RequestBody LoginRequest request,
                               HttpServletResponse httpResponse) {
        AuthResponse response = authService.login(request);
        setAuthCookies(httpResponse, response);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/refresh")
    ResponseEntity<Void> refresh(HttpServletRequest httpRequest,
                                 HttpServletResponse httpResponse) {
        String refreshToken = CookieHelper.getRefreshToken(httpRequest).orElse(null);
        AuthResponse response = authService.refresh(refreshToken);
        setAuthCookies(httpResponse, response);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/logout")
    ResponseEntity<Void> logout(HttpServletRequest httpRequest,
                                HttpServletResponse httpResponse) {
        String refreshToken = CookieHelper.getRefreshToken(httpRequest).orElse(null);
        authService.logout(refreshToken);
        CookieHelper.removeCookies(httpResponse);
        return ResponseEntity.noContent().build();
    }

    /**
     * Session check endpoint — returns basic user info if a valid JWT cookie is present.
     * The Angular frontend calls this on boot to hydrate its session state.
     */
    @GetMapping("/me")
    ResponseEntity<SessionResponse> me(@AuthenticationPrincipal Jwt jwt) {
        if (jwt == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String userId = jwt.getSubject();
        Optional<SessionResponse> session = authService.getSession(userId);
        return session.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    private void setAuthCookies(HttpServletResponse response, AuthResponse authResponse) {
        CookieHelper.setAccessTokenCookie(response, authResponse.accessToken(),
                authResponse.accessTokenExpiresAt());
        CookieHelper.setRefreshTokenCookie(response, authResponse.refreshToken(),
                jwtProperties.getRefreshTokenTtl());
    }
}
