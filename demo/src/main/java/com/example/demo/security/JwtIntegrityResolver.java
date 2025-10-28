package com.example.demo.security;

import com.example.demo.entity.User;
import com.example.demo.model.UserPrincipal;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Resolves user identity and integrity level from demo header or JWT token
 * Retrieves user data from database
 */
@Component
@RequiredArgsConstructor
public class JwtIntegrityResolver {

    private final UserRepository userRepository;

    /**
     * Resolve user from demo header value by querying database
     * 
     * @param demoUser value from X-Demo-User header (username)
     * @return UserPrincipal or null if not found
     */
    public UserPrincipal resolveFromDemoHeader(String demoUser) {
        if (demoUser == null || demoUser.isBlank()) {
            return null;
        }

        // Query database for user by username
        return userRepository.findByUsername(demoUser)
                .filter(User::getActive) // Only active users
                .map(user -> UserPrincipal.of(user.getUsername(), user.getUserGroup()))
                .orElse(null);
    }

    /**
     * Resolve user from username (used by JWT authentication)
     * 
     * @param username the username
     * @return UserPrincipal or null if not found
     */
    public UserPrincipal resolveFromUsername(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }

        return userRepository.findByUsername(username)
                .filter(User::getActive)
                .map(user -> UserPrincipal.of(user.getUsername(), user.getUserGroup()))
                .orElse(null);
    }

    /**
     * Check if demo user exists in database
     */
    public boolean isValidDemoUser(String demoUser) {
        if (demoUser == null || demoUser.isBlank()) {
            return false;
        }

        return userRepository.findByUsername(demoUser)
                .map(User::getActive)
                .orElse(false);
    }
}
