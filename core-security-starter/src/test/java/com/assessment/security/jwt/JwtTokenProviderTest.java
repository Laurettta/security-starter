package com.assessment.security.jwt;

import com.assessment.security.properties.SecurityProperties;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        SecurityProperties properties = new SecurityProperties();
        properties.getJwt().setSecret("unit-test-secret-key-that-is-at-least-256-bits-long-for-hs256-algorithm");
        properties.getJwt().setExpirationMs(3600000); // 1 hour
        jwtTokenProvider = new JwtTokenProvider(properties);
    }

    @Test
    @DisplayName("Should generate a non-null JWT token")
    void generateToken_returnsNonNullToken() {
        String token = jwtTokenProvider.generateToken(1L, "admin", List.of("ROLE_ADMIN"));

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    @DisplayName("Should generate a token with 3 parts (header.payload.signature)")
    void generateToken_hasThreeParts() {
        String token = jwtTokenProvider.generateToken(1L, "admin", List.of("ROLE_ADMIN"));
        String[] parts = token.split("\\.");

        assertEquals(3, parts.length, "JWT should have 3 parts separated by dots");
    }

    @Test
    @DisplayName("Should validate a valid token successfully")
    void validateToken_withValidToken_returnsTrue() {
        String token = jwtTokenProvider.generateToken(1L, "testuser", List.of("ROLE_USER"));

        assertTrue(jwtTokenProvider.validateToken(token));
    }

    @Test
    @DisplayName("Should reject an invalid/tampered token")
    void validateToken_withInvalidToken_returnsFalse() {
        assertFalse(jwtTokenProvider.validateToken("invalid.token.here"));
    }

    @Test
    @DisplayName("Should reject a null token")
    void validateToken_withNull_returnsFalse() {
        assertFalse(jwtTokenProvider.validateToken(null));
    }

    @Test
    @DisplayName("Should reject an empty token")
    void validateToken_withEmptyString_returnsFalse() {
        assertFalse(jwtTokenProvider.validateToken(""));
    }

    @Test
    @DisplayName("Should extract correct username from token")
    void getUsername_returnsCorrectUsername() {
        String token = jwtTokenProvider.generateToken(1L, "admin", List.of("ROLE_ADMIN"));

        assertEquals("admin", jwtTokenProvider.getUsername(token));
    }

    @Test
    @DisplayName("Should extract correct userId from token")
    void getUserId_returnsCorrectUserId() {
        String token = jwtTokenProvider.generateToken(42L, "testuser", List.of("ROLE_USER"));

        assertEquals(42L, jwtTokenProvider.getUserId(token));
    }

    @Test
    @DisplayName("Should extract correct roles from token")
    void getRoles_returnsCorrectRoles() {
        List<String> roles = List.of("ROLE_ADMIN", "ROLE_USER");
        String token = jwtTokenProvider.generateToken(1L, "admin", roles);

        List<String> extractedRoles = jwtTokenProvider.getRoles(token);

        assertEquals(2, extractedRoles.size());
        assertTrue(extractedRoles.contains("ROLE_ADMIN"));
        assertTrue(extractedRoles.contains("ROLE_USER"));
    }

    @Test
    @DisplayName("Should include all required claims in token")
    void getClaims_containsAllRequiredClaims() {
        String token = jwtTokenProvider.generateToken(1L, "admin", List.of("ROLE_ADMIN"));
        Claims claims = jwtTokenProvider.getClaims(token);

        assertNotNull(claims.getSubject(), "subject (username) should be present");
        assertNotNull(claims.get("userId"), "userId claim should be present");
        assertNotNull(claims.get("roles"), "roles claim should be present");
        assertNotNull(claims.getIssuedAt(), "issuedAt should be present");
        assertNotNull(claims.getExpiration(), "expiration should be present");
    }

    @Test
    @DisplayName("Should reject a token signed with a different secret")
    void validateToken_withDifferentSecret_returnsFalse() {
        // Generate token with current provider
        String token = jwtTokenProvider.generateToken(1L, "admin", List.of("ROLE_ADMIN"));

        // Create a new provider with a different secret
        SecurityProperties differentProperties = new SecurityProperties();
        differentProperties.getJwt().setSecret("completely-different-secret-key-that-is-also-256-bits-long-for-security");
        JwtTokenProvider differentProvider = new JwtTokenProvider(differentProperties);

        assertFalse(differentProvider.validateToken(token));
    }

    @Test
    @DisplayName("Should reject an expired token")
    void validateToken_withExpiredToken_returnsFalse() {
        // Create provider with 0ms expiration (token expires immediately)
        SecurityProperties properties = new SecurityProperties();
        properties.getJwt().setSecret("unit-test-secret-key-that-is-at-least-256-bits-long-for-hs256-algorithm");
        properties.getJwt().setExpirationMs(0);
        JwtTokenProvider expiredProvider = new JwtTokenProvider(properties);

        String token = expiredProvider.generateToken(1L, "admin", List.of("ROLE_ADMIN"));

        assertFalse(expiredProvider.validateToken(token));
    }
}
