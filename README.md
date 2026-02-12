# Authentication & Authorization System – Spring Boot Assessment

## Overview

This project was built as part of a Spring Boot security assessment.
The goal was to implement a JWT-based authentication and role-based authorization system in a clean, modular, and production-friendly way.

Rather than placing all security logic inside a single application, I separated the security concerns into a reusable Spring Boot Starter (`core-security-starter`). This allows the same security setup to be plugged into other services with minimal configuration.

A sample application is included to demonstrate how the starter is consumed and to verify the full authentication and authorization flow end to end.

## Project Structure

```
security-assessment/
├── pom.xml                          # Parent POM (reactor)
├── core-security-starter/           # Reusable security library (Module 1)
│   ├── autoconfigure/               # Spring Boot auto-configuration
│   ├── jwt/                         # JWT generation, validation, parsing
│   ├── filter/                      # JWT filter + request logging filter
│   ├── exception/                   # 401/403 handlers and global error handling
│   └── properties/                  # External configuration properties
│
├── sample-application/              # Example app consuming the starter (Module 2)
│   ├── controller/                  # Auth, Public, User, Admin endpoints
│   ├── dto/                         # Request/response models with validation
│   ├── entity/                      # JPA entities
│   ├── repository/                  # Spring Data repositories
│   ├── service/                     # UserDetailsService implementation
│   └── config/                      # Data seeder
│
└── README.md
```

The idea behind this structure is simple:

- **Starter module** → reusable security infrastructure
- **Sample app** → shows how easily it can be plugged into a real service

## Prerequisites

- Java 17+
- Maven 3.8+

## Build & Run

### Build the entire project

```bash
mvn clean install
```

This builds both modules, runs all tests, and installs the starter into your local Maven repository.

### Run the sample application

```bash
cd sample-application
mvn spring-boot:run
```

The application starts on:

```
http://localhost:8081
```

It uses an H2 in-memory database.

To change the port, update:

```
sample-application/src/main/resources/application.properties
```

### Seeded Users

Two users are created automatically at startup:

| Username | Password  | Role       |
|----------|-----------|------------|
| admin    | admin123  | ROLE_ADMIN |
| user     | user123   | ROLE_USER  |

## API Endpoints

### Public (no authentication required)

| Method | URL                  | Description   |
|--------|----------------------|---------------|
| GET    | `/api/public/health` | Health check  |

### Authentication

| Method | URL              | Description                |
|--------|------------------|----------------------------|
| POST   | `/api/auth/login`| Authenticate and receive JWT |

### Authenticated (valid JWT required)

| Method | URL            | Description          |
|--------|----------------|----------------------|
| GET    | `/api/user/me` | Current user profile |

### Admin Only (ROLE_ADMIN)

| Method | URL               | Description     |
|--------|-------------------|-----------------|
| GET    | `/api/admin/users`| List all users  |

## Example Requests

### 1. Health Check

```bash
curl http://localhost:8081/api/public/health
```

### 2. Login

```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "admin123"}'
```

Response includes a JWT token.

### 3. Access secured endpoint

```bash
curl http://localhost:8081/api/user/me \
  -H "Authorization: Bearer <token>"
```

### 4. Access admin endpoint

```bash
curl http://localhost:8081/api/admin/users \
  -H "Authorization: Bearer <admin-token>"
```

If a non-admin token is used, the API returns a **403 Forbidden** response.

## Design Decisions

### Why a multi-module setup?

I separated the security logic into a dedicated starter so it can be reused across multiple services without duplicating configuration. The sample application simply adds the dependency and gets the full security setup automatically.

### Auto-configuration

The starter uses Spring Boot 3 auto-configuration:

- `@AutoConfiguration`
- `AutoConfiguration.imports`
- `@ConditionalOnMissingBean`

This makes the configuration:

- **Plug-and-play** by default
- **Fully customizable** if the consuming application wants to override anything (e.g., `SecurityFilterChain`).

### Authentication Approach

- Stateless JWT authentication
- No server-side sessions
- Token contains:
  - `userId`
  - `username`
  - `roles`
  - `expiration`
- Each request is validated by `JwtAuthenticationFilter`, which populates the Spring Security context.
- Passwords are hashed using **BCrypt**.
- JWT implementation uses **JJWT 0.12.x** with modern `SecretKey` support.

### Authorization

- URL-based rules:
  - `/api/admin/**` → `ROLE_ADMIN`
- Public endpoints configurable via:
  ```
  app.security.public-endpoints
  ```
- Method-level security enabled via:
  ```
  @EnableMethodSecurity
  ```

### Cross-Cutting Features (Handled in the Starter)

- JWT validation filter
- Request logging (method, URI, user, status, duration)
- Consistent error responses for:
  - 401 Unauthorized
  - 403 Forbidden
  - Validation errors
  - Unexpected exceptions
- Externalized configuration via `SecurityProperties`

Example configuration:

```properties
app.security.jwt.secret=your-secret-key
app.security.jwt.expiration-ms=86400000
app.security.jwt.header-name=Authorization
app.security.jwt.token-prefix=Bearer
```

## Testing Strategy

### Unit Tests (starter)

- Token generation and validation
- Expired and tampered tokens
- Error response formatting
- Security properties configuration
- Authentication and access-denied handlers

### Integration Tests (sample app)

- Login success and failure scenarios
- Public endpoint accessibility
- Access with valid/invalid/missing tokens
- Admin endpoint authorization checks
- Context load smoke test


This project focuses on:

- Clean separation of concerns
- Reusability through a Spring Boot starter
- Production-style security practices
- Strong testing coverage
- Easy customization for consuming applications

