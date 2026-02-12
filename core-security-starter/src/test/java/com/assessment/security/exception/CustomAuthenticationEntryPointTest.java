package com.assessment.security.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;

import static org.junit.jupiter.api.Assertions.*;

class CustomAuthenticationEntryPointTest {

    private CustomAuthenticationEntryPoint entryPoint;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        entryPoint = new CustomAuthenticationEntryPoint();
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        objectMapper = new ObjectMapper();
    }

    @Test
    @DisplayName("Should return 401 status code")
    void commence_returns401() throws Exception {
        request.setRequestURI("/api/user/me");

        entryPoint.commence(request, response, new BadCredentialsException("Bad credentials"));

        assertEquals(401, response.getStatus());
    }

    @Test
    @DisplayName("Should return JSON content type")
    void commence_returnsJsonContentType() throws Exception {
        request.setRequestURI("/api/user/me");

        entryPoint.commence(request, response, new BadCredentialsException("Bad credentials"));

        assertEquals("application/json", response.getContentType());
    }

    @Test
    @DisplayName("Should return proper error response body")
    void commence_returnsProperErrorBody() throws Exception {
        request.setRequestURI("/api/user/me");

        entryPoint.commence(request, response, new BadCredentialsException("Bad credentials"));

        String body = response.getContentAsString();
        assertNotNull(body);
        assertTrue(body.contains("\"status\":401"));
        assertTrue(body.contains("\"error\":\"Unauthorized\""));
        assertTrue(body.contains("\"path\":\"/api/user/me\""));
    }
}
