package com.nexus.backend.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilsTest {

    private static final String TEST_SECRET = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";
    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        // 3600000ms = 1 hour validity
        jwtUtils = new JwtUtils(TEST_SECRET, 3600000L);
    }

    @Test
    @DisplayName("1. Successfully generates valid JWT and extracts subject email")
    void testGenerateAndExtractToken() {
        String email = "analyst@nexus.security";
        String token = jwtUtils.generateToken(email, "ROLE_USER", 42L);

        assertNotNull(token);
        assertTrue(token.split("\\.").length == 3); // Valid JWT 3-part structure

        String extractedEmail = jwtUtils.extractEmail(token);
        assertEquals(email, extractedEmail);
    }

    @Test
    @DisplayName("2. Validates token accurately against matching user email")
    void testTokenValidationSuccess() {
        String email = "user@nexus.io";
        String token = jwtUtils.generateToken(email, "ROLE_USER", 1L);

        assertTrue(jwtUtils.isTokenValid(token, email));
        assertFalse(jwtUtils.isTokenValid(token, "other@nexus.io"));
    }

    @Test
    @DisplayName("3. Expired token returns false on validation")
    void testExpiredTokenValidation() {
        // Create instance with negative expiration
        JwtUtils expiredJwtUtils = new JwtUtils(TEST_SECRET, -1000L);
        String token = expiredJwtUtils.generateToken("expired@nexus.io", "ROLE_USER", 1L);

        assertFalse(jwtUtils.isTokenValid(token, "expired@nexus.io"));
    }

    @Test
    @DisplayName("4. Malformed or tampered token fails validation safely")
    void testMalformedTokenValidation() {
        assertFalse(jwtUtils.isTokenValid("invalid.tampered.token", "user@nexus.io"));
        assertFalse(jwtUtils.isTokenValid("", "user@nexus.io"));
        assertFalse(jwtUtils.isTokenValid(null, "user@nexus.io"));
    }
}
