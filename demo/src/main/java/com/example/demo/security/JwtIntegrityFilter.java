package com.example.demo.security;

import com.example.demo.model.UserPrincipal;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Filter that extracts user identity from JWT access token in Authorization
 * header
 * and sets up SecurityContext with proper authorities and integrity level
 */
@Component
@RequiredArgsConstructor
public class JwtIntegrityFilter extends OncePerRequestFilter {

    private final JwtIntegrityResolver jwtIntegrityResolver;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        try {
            // Extract JWT token from Authorization header
            String jwt = getJwtFromRequest(request);

            if (jwt != null && jwtTokenProvider.validateToken(jwt)) {
                // Get username from token
                String username = jwtTokenProvider.getUsernameFromToken(jwt);

                // Resolve user from database
                UserPrincipal principal = jwtIntegrityResolver.resolveFromUsername(username);

                if (principal != null) {
                    // Set integrity level in ThreadLocal
                    SecurityUtil.setCurrentIntegrityLevel(principal.integrityLevel());

                    // Build authorities
                    List<SimpleGrantedAuthority> authorities = buildAuthorities(principal);

                    // Create authentication token with UserPrincipal as principal
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            principal,
                            null,
                            authorities);

                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // Set in SecurityContext
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }

            filterChain.doFilter(request, response);
        } finally {
            // Clean up ThreadLocal after request
            SecurityUtil.clear();
        }
    }

    /**
     * Extract JWT token from Authorization header
     * Expected format: "Bearer <token>"
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    /**
     * Build Spring Security authorities from UserPrincipal
     */
    private List<SimpleGrantedAuthority> buildAuthorities(UserPrincipal principal) {
        if (principal.userGroup().name().equals("ADMIN")) {
            return List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
        }
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }
}
