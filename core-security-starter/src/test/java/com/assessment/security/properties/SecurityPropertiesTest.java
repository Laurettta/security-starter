package com.assessment.security.properties;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SecurityPropertiesTest {

    @Test
    @DisplayName("Should have sensible default values")
    void defaults_areSet() {
        SecurityProperties properties = new SecurityProperties();

        assertNotNull(properties.getJwt());
        assertNotNull(properties.getJwt().getSecret());
        assertEquals(86400000, properties.getJwt().getExpirationMs());
        assertEquals("Authorization", properties.getJwt().getHeaderName());
        assertEquals("Bearer ", properties.getJwt().getTokenPrefix());
    }

    @Test
    @DisplayName("Should have default public endpoints")
    void defaultPublicEndpoints_areSet() {
        SecurityProperties properties = new SecurityProperties();

        String[] publicEndpoints = properties.getPublicEndpoints();
        assertNotNull(publicEndpoints);
        assertEquals(2, publicEndpoints.length);
        assertEquals("/api/public/**", publicEndpoints[0]);
        assertEquals("/api/auth/**", publicEndpoints[1]);
    }

    @Test
    @DisplayName("Should allow overriding JWT properties")
    void jwt_propertiesCanBeOverridden() {
        SecurityProperties properties = new SecurityProperties();
        properties.getJwt().setSecret("custom-secret");
        properties.getJwt().setExpirationMs(7200000);

        assertEquals("custom-secret", properties.getJwt().getSecret());
        assertEquals(7200000, properties.getJwt().getExpirationMs());
    }

    @Test
    @DisplayName("Should allow overriding public endpoints")
    void publicEndpoints_canBeOverridden() {
        SecurityProperties properties = new SecurityProperties();
        properties.setPublicEndpoints(new String[]{"/custom/**"});

        assertEquals(1, properties.getPublicEndpoints().length);
        assertEquals("/custom/**", properties.getPublicEndpoints()[0]);
    }
}
