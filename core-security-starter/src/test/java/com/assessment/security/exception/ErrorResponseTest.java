package com.assessment.security.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ErrorResponseTest {

    @Test
    @DisplayName("Should build ErrorResponse with all fields")
    void builder_setsAllFields() {
        ErrorResponse response = ErrorResponse.builder()
                .status(401)
                .error("Unauthorized")
                .message("Authentication required")
                .path("/api/user/me")
                .build();

        assertEquals(401, response.getStatus());
        assertEquals("Unauthorized", response.getError());
        assertEquals("Authentication required", response.getMessage());
        assertEquals("/api/user/me", response.getPath());
    }

    @Test
    @DisplayName("Should auto-generate timestamp when not provided")
    void builder_generatesTimestamp() {
        ErrorResponse response = ErrorResponse.builder()
                .status(403)
                .error("Forbidden")
                .message("Access denied")
                .path("/api/admin/users")
                .build();

        assertNotNull(response.getTimestamp());
        assertFalse(response.getTimestamp().isEmpty());
    }

    @Test
    @DisplayName("Timestamp should be in yyyy-MM-dd HH:mm:ss format")
    void timestamp_hasCorrectFormat() {
        ErrorResponse response = ErrorResponse.builder()
                .status(500)
                .error("Internal Server Error")
                .message("Unexpected error")
                .path("/api/test")
                .build();

        // Format: yyyy-MM-dd HH:mm:ss → e.g., 2026-02-12 10:30:45
        assertTrue(response.getTimestamp().matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"),
                "Timestamp should match yyyy-MM-dd HH:mm:ss pattern but was: " + response.getTimestamp());
    }

    @Test
    @DisplayName("Should handle null optional fields gracefully")
    void builder_handlesNullPath() {
        ErrorResponse response = ErrorResponse.builder()
                .status(500)
                .error("Internal Server Error")
                .message("Something went wrong")
                .build();

        assertEquals(500, response.getStatus());
        assertNull(response.getPath());
    }
}
