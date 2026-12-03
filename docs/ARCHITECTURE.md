# CareerFlow Architecture

**Purpose:** A student career-guidance portfolio application that demonstrates REST API design, document processing, scoring, matching, persistence and a modern web interface without unnecessary enterprise complexity.

## 1. High-level architecture

```text
React 18 + Vite
      |
      | HTTP / JSON + multipart upload
      v
Spring Boot REST API
      |
      +--> Candidate and career-profile modules
      |
      +--> Resume extraction (Apache Tika)
      |       +--> Deterministic skill/section analysis
      |       +--> Optional Gemini analysis (backend key only)
      |               +--> Deterministic fallback
      |
      +--> Readiness scoring service (transparent 100-point rubric)
      |
      +--> Job recommendation service (deterministic skill overlap)
      |
      v
Spring Data JPA
      |
      +--> H2 (local development/demo)
      |
      +--> PostgreSQL (prod profile) + Flyway migrations
```

## 2. Main request flow

1. A student enters profile details in the React application.
2. React sends JSON to the Spring Boot API.
3. The controller validates the request DTO.
4. The service applies business rules and calls a JPA repository.
5. The repository stores or retrieves data from the configured database.
6. The controller returns a response DTO; the browser updates the dashboard.

Resume processing follows the same flow, except the browser sends multipart form data. Apache Tika extracts readable text, which is stored with resume metadata. The original file bytes are not persisted.

## 3. Scoring and recommendations

The readiness score and job match percentage are different measurements.

- **Readiness score:** profile evidence and completeness across skills (25), academics (20), projects (20), experience (15), resume quality (10) and certifications (10).
- **Job match:** percentage of the job's detected skills that overlap with the student's skills and resume evidence.

The recommendation engine is deterministic and keyword-based. It returns matched skills and skill gaps so a student can understand the result. Gemini is optional and enhances resume analysis only; it does not decide the readiness score or rank jobs.

## 4. Persistence

- Local development uses H2 in-memory storage; records reset when the backend stops.
- The standard Docker Compose demo uses file-backed H2 for convenient local demonstrations.
- The separate production profile uses PostgreSQL, credentials from environment variables, Flyway SQL migrations and Hibernate `ddl-auto=validate`.
- The PostgreSQL profile is configuration, not a deployed service. The Compose stack still needs a real local smoke test before claiming production readiness.

The resume text property is explicitly mapped to PostgreSQL `TEXT`, matching the Flyway schema and avoiding a large-object/OID mapping mismatch.

## 5. Package organisation

```text
com.dhaman.campusplacement/
├── application/  # Job application workflow and status transitions
├── candidate/    # Student identity and basic profile details
├── career/       # Career profile, resume extraction, scoring and matching
├── common/       # Shared API errors and exceptions
├── config/       # Web configuration
├── health/       # Health endpoint
└── job/          # Job catalogue
```

## 6. Security boundary

Authentication and ownership enforcement are not implemented yet. Candidate IDs are currently identifiers, not proof of identity. The API must not be exposed publicly or used with real student resumes until authenticated sessions, ownership checks, role restrictions, production CORS and a data-retention policy are implemented.

## 7. Testing and CI

GitHub Actions currently runs:
- Java 17 Maven `clean verify`.
- Node.js 20 frontend production build.
- Backend and frontend Docker image builds.

The current automated tests cover the existing API/business logic, resume validation and extraction, readiness scoring, and deterministic skill matching. Remaining verification includes PostgreSQL startup/migration against a real database, browser end-to-end flows, accessibility checks and the final security review.
