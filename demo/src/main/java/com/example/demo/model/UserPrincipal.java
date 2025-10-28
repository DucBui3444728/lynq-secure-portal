package com.example.demo.model;

import com.example.demo.entity.User;

/**
 * Immutable user principal containing username, group, and integrity level
 */
public record UserPrincipal(
        String username,
        User.UserGroup userGroup,
        IntegrityLevel integrityLevel) {
    /**
     * Map UserGroup to IntegrityLevel according to Biba requirements
     */
    public static IntegrityLevel mapGroupToIntegrityLevel(User.UserGroup group) {
        return switch (group) {
            case ADMIN -> IntegrityLevel.TOP_SECRET; // Admin has TOP_SECRET level per spec
            case TOP_SECRET -> IntegrityLevel.TOP_SECRET;
            case SECRET -> IntegrityLevel.SECRET;
            case UNCLASSIFIED -> IntegrityLevel.UNCLASSIFIED;
        };
    }

    /**
     * Create UserPrincipal from username and group
     */
    public static UserPrincipal of(String username, User.UserGroup group) {
        return new UserPrincipal(username, group, mapGroupToIntegrityLevel(group));
    }
}
