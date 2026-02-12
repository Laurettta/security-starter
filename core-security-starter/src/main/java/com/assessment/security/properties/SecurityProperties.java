package com.assessment.security.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.security")
public class SecurityProperties {

    private Jwt jwt = new Jwt();
    private String[] publicEndpoints = {"/api/public/**", "/api/auth/**"};

    @Getter
    @Setter
    public static class Jwt {
        private String secret = "default-secret-key-that-should-be-overridden-in-production-environment-min-256-bits";
        private long expirationMs = 86400000; // 24 hours
        private String headerName = "Authorization";
        private String tokenPrefix = "Bearer ";
    }
}
