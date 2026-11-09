package com.aotr.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class OwnershipAuthorizationService {

    public UUID requireUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getName() == null) {
            throw new AuthenticationCredentialsNotFoundException("Authentication required");
        }
        try {
            return UUID.fromString(authentication.getName());
        } catch (IllegalArgumentException exception) {
            throw new AuthenticationCredentialsNotFoundException("Invalid authenticated subject");
        }
    }

    public void requireOwner(Authentication authentication, UUID ownerId) {
        if (!requireUser(authentication).equals(ownerId)) {
            throw new AccessDeniedException("Resource ownership denied");
        }
    }
}
