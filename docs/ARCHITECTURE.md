# Architecture Overview

**Status:** Proposed design. This document describes the intended architecture; it is not a claim that the components have already been implemented.

## 1. High-level design

The first release will be a single Spring Boot REST application backed by a relational database.

```text
Client (browser / API testing tool)
              |
              | HTTPS + JSON
              v
       REST Controllers
              |
       Validation + Security
              |
              v
        Service Layer
       (business rules)
              |
              v
      Repository Layer
       (Spring Data JPA)
              |
              v
          MySQL DB
```

The client is untrusted. Authentication, authorisation, validation, and ownership checks must happen on the server.

## 2. Proposed package organisation

The exact package root will be selected when the Spring Boot project is generated. The intended feature-oriented organisation is:

```text
<base-package>/
├── auth/
│   ├── controller/
│   ├── dto/
│   └── service/
├── user/
│   ├── controller/
│   ├── dto/
│   ├── entity/
│   ├── repository/
│   └── service/
├── job/
│   ├── controller/
│   ├── dto/
│   ├── entity/
│   ├── repository/
│   └── service/
├── application/
│   ├── controller/
│   ├── dto/
│   ├── entity/
│   ├── repository/
│   └── service/
├── config/
└── common/
    ├── exception/
    └── response/
```

Controllers handle HTTP concerns. Services enforce business rules. Repositories handle persistence. DTOs define the API contract and prevent persistence entities from being exposed directly.

## 3. Request lifecycle

1. A client sends an HTTP request.
2. The security layer checks whether the route requires authentication.
3. The request body and parameters are validated.
4. The controller maps the request to a service call.
5. The service checks business rules and resource ownership.
6. A repository reads or writes database records.
7. The controller returns a suitable response DTO and HTTP status.

## 4. Security design

Planned controls:
- Password hashing with Spring Security's password-encoding support.
- Short-lived, signed access tokens if JWT is retained after implementation review.
- Signing keys provided through environment variables or a secrets manager.
- Explicit route-level and service-level authorisation.
- Ownership checks for recruiter-owned jobs and candidate-owned applications.
- Input validation and safe error handling.
- No secrets committed to Git.

JWT is a design choice to validate during implementation, not a completed security feature. Token expiry, signing algorithm, key strength, and revocation/logout behaviour must be considered.

## 5. Error handling

The API should use a consistent error structure containing:
- Timestamp
- HTTP status
- Stable error code
- Human-readable message
- Optional field validation details
- Request path

Responses must not expose stack traces, SQL details, passwords, tokens, or secret configuration.

## 6. Testing strategy

- Unit tests for service-layer business rules.
- Repository tests for persistence constraints and queries.
- Web/controller tests for request validation and HTTP behaviour.
- Security tests for unauthorised and forbidden requests.
- Integration tests for end-to-end application workflows.

A feature is not marked complete solely because its source file exists; relevant tests must pass.
