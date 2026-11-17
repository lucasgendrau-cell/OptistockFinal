package com.web_app.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Acces null-safe a l'utilisateur connecte (renseigne par
 * CookieJwtAuthenticationFilter a partir du JWT du cookie). Centralise la
 * logique auparavant dupliquee dans plusieurs controllers.
 */
public final class CurrentUser {

    private CurrentUser() {
    }

    public static String username() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null ? authentication.getName() : null;
    }

    public static String role() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return null;
        }
        return authentication.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse(null);
    }

    public static Long supplierId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return null;
        }
        Object details = authentication.getDetails();
        return details instanceof Long id ? id : null;
    }

    public static boolean hasAnyRole(String... roles) {
        String current = role();
        for (String role : roles) {
            if (role.equals(current)) {
                return true;
            }
        }
        return false;
    }
}
