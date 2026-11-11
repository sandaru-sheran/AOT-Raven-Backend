package com.aotr.dto.response;

import java.time.Instant;
import java.util.UUID;

/**
 * Lightweight response returned by {@code GET /api/v1/auth/me} to hydrate
 * the frontend session state without exposing sensitive token values.
 */
public record SessionResponse(
        UUID userId,
        String email,
        Instant accessTokenExpiresAt
) {
}
