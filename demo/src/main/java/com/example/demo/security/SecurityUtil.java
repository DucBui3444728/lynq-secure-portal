package com.example.demo.security;

import com.example.demo.model.IntegrityLevel;
import com.example.demo.model.UserPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Utility class for accessing current user's security information
 */
public class SecurityUtil {

    private static final ThreadLocal<IntegrityLevel> currentIntegrityLevel = new ThreadLocal<>();

    /**
     * Set the current user's integrity level (called by filter)
     */
    public static void setCurrentIntegrityLevel(IntegrityLevel level) {
        currentIntegrityLevel.set(level);
    }

    /**
     * Get the current user's integrity level
     */
    public static IntegrityLevel getCurrentIntegrityLevel() {
        IntegrityLevel level = currentIntegrityLevel.get();
        if (level == null) {
            throw new IllegalStateException("No integrity level set for current request");
        }
        return level;
    }

    /**
     * Get the current username from SecurityContext
     */
    public static String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("No authenticated user");
        }
        return auth.getName();
    }

    /**
     * Get the current UserPrincipal from SecurityContext
     */
    public static UserPrincipal getCurrentUserPrincipal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("No authenticated user");
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof UserPrincipal) {
            return (UserPrincipal) principal;
        }
        throw new IllegalStateException("Principal is not of type UserPrincipal");
    }

    /**
     * Clear the current integrity level (called after request)
     */
    public static void clear() {
        currentIntegrityLevel.remove();
    }
}
