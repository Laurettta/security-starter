package com.assessment.security.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;

import static org.junit.jupiter.api.Assertions.*;

class CustomAccessDeniedHandlerTest {

    private CustomAccessDeniedHandler handler;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        handler = new CustomAccessDeniedHandler();
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
    }

    @Test
    @DisplayName("Should return 403 status code")
    void handle_returns403() throws Exception {
        request.setRequestURI("/api/admin/users");

        handler.handle(request, response, new AccessDeniedException("Access denied"));

        assertEquals(403, response.getStatus());
    }

    @Test
    @DisplayName("Should return JSON content type")
    void handle_returnsJsonContentType() throws Exception {
        request.setRequestURI("/api/admin/users");

        handler.handle(request, response, new AccessDeniedException("Access denied"));

        assertEquals("application/json", response.getContentType());
    }

    @Test
    @DisplayName("Should return proper error response body")
    void handle_returnsProperErrorBody() throws Exception {
        request.setRequestURI("/api/admin/users");

        handler.handle(request, response, new AccessDeniedException("Access denied"));

        String body = response.getContentAsString();
        assertNotNull(body);
        assertTrue(body.contains("\"status\":403"));
        assertTrue(body.contains("\"error\":\"Forbidden\""));
        assertTrue(body.contains("\"path\":\"/api/admin/users\""));
    }
}
