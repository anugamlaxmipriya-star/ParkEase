package com.parkease.security;

import org.springframework.security.core.Authentication;

/**
 * Helper methods for inspecting the authenticated principal.
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static boolean isAdmin(Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }
}
