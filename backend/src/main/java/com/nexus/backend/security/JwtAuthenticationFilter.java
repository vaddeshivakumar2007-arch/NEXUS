package com.nexus.backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;

    // Constructor-based Dependency Injection
    public JwtAuthenticationFilter(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        // 1. Inspect the incoming Authorization HTTP Header
        final String authHeader = request.getHeader("Authorization");

        // 2. If the header is missing or does not start with "Bearer ", pass down filter chain
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Extract the JWT token (substring after "Bearer ")
        final String jwt = authHeader.substring(7);

        try {
            // 4. Extract user identity (email) from token claims
            final String userEmail = jwtUtils.extractEmail(jwt);

            // 5. If user email exists and current thread is not yet authenticated
            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // 6. Cryptographically validate signature and check expiration
                if (jwtUtils.isTokenValid(jwt, userEmail)) {
                    String role = jwtUtils.extractClaim(jwt, claims -> claims.get("role", String.class));
                    if (role == null || role.trim().isEmpty()) {
                        role = "ROLE_USER";
                    }

                    List<SimpleGrantedAuthority> authorities = Collections.singletonList(new SimpleGrantedAuthority(role));

                    // 7. Create authenticated principal token
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userEmail,
                            null, // Credentials are not kept in memory
                            authorities
                    );

                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // 8. Store authenticated user in Spring Security's SecurityContext
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            // Malformed, tampered, or expired tokens simply fail authentication safely without crashing
            logger.warn("JWT authentication processing error: " + e.getMessage());
        }

        // 9. Proceed with remaining filter chain
        filterChain.doFilter(request, response);
    }
}
