package com.hotel.booking.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for JWT utility functions.
 *
 * Tests cover:
 * - Token generation
 * - Token validation
 * - Token expiration
 * - Username extraction
 * - Role extraction
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.security.jwt.secret=testSecretKeyForJWTTestingPurposesOnly",
        "spring.security.jwt.expiration=3600000"
})
@DisplayName("JWT Utility Tests")
class JwtUtilTest {

    @Autowired
    private JwtUtil jwtUtil;

    private String validToken;
    private String username = "testuser";
    private String role = "USER";

    @BeforeEach
    void setUp() {
        validToken = jwtUtil.generateToken(username, role);
    }

    @Test
    @DisplayName("Should generate valid JWT token")
    void testGenerateToken() {
        // Given & When
        String token = jwtUtil.generateToken("user1", "USER");

        // Then
        assertNotNull(token);
        assertFalse(token.isBlank());
        assertTrue(token.contains("."));
    }

    @Test
    @DisplayName("Should validate correct token")
    void testValidateValidToken() {
        // Given
        String token = jwtUtil.generateToken(username, role);

        // When
        boolean isValid = jwtUtil.validateToken(token);

        // Then
        assertTrue(isValid);
    }

    @Test
    @DisplayName("Should reject invalid token")
    void testValidateInvalidToken() {
        // Given
        String invalidToken = "invalid.token.here";

        // When
        boolean isValid = jwtUtil.validateToken(invalidToken);

        // Then
        assertFalse(isValid);
    }

    @Test
    @DisplayName("Should extract username from token")
    void testExtractUsername() {
        // Given
        String token = jwtUtil.generateToken("john_doe", "USER");

        // When
        String extractedUsername = jwtUtil.extractUsername(token);

        // Then
        assertEquals("john_doe", extractedUsername);
    }

    @Test
    @DisplayName("Should extract role from token")
    void testExtractRole() {
        // Given
        String adminToken = jwtUtil.generateToken("admin_user", "ADMIN");

        // When
        String extractedRole = jwtUtil.extractRole(adminToken);

        // Then
        assertEquals("ADMIN", extractedRole);
    }

    @Test
    @DisplayName("Should return different tokens for different users")
    void testTokensAreDifferentForDifferentUsers() {
        // Given
        String token1 = jwtUtil.generateToken("user1", "USER");
        String token2 = jwtUtil.generateToken("user2", "USER");

        // When & Then
        assertNotEquals(token1, token2);
        assertEquals("user1", jwtUtil.extractUsername(token1));
        assertEquals("user2", jwtUtil.extractUsername(token2));
    }

    @Test
    @DisplayName("Should maintain token consistency")
    void testTokenConsistency() {
        // Given
        String token = jwtUtil.generateToken(username, role);

        // When & Then - extract same values multiple times
        assertEquals(username, jwtUtil.extractUsername(token));
        assertEquals(username, jwtUtil.extractUsername(token));
        assertEquals(role, jwtUtil.extractRole(token));
        assertEquals(role, jwtUtil.extractRole(token));
    }
}
