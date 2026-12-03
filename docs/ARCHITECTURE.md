# CareerFlow Architecture

**Status:** The portfolio implementation contains a React/Vite student workspace and a Spring Boot REST backend. Resume extraction, first-pass skill/section detection, readiness scoring and keyword-based job matching are implemented. A connected generative AI provider and production identity/security layer remain future milestones.

## 1. High-level architecture

```text
React + Vite student workspace
          |
          | HTTP / JSON + multipart upload
          v
Spring Boot REST API
          |
          +--> Candidate profile module
          |
          +--> Career profile module
          |       |
          |       +--> Apache Tika document text extraction
          |       +--> Resume skill/section analysis
          |       +--> Readiness scoring
          |       +--> Job recommendation engine
          |
          +--> Job catalogue / synthetic demo data
          |
          v
Spring Data JPA
          |
          v
H2 in-memory development database
```

## 2. Package organisation

```text
com.dhaman.campusplacement/
├── application/  # Existing application workflow
├── candidate/    # Student identity and basic details
├── career/       # Career profile, resume extraction, scoring, analysis and matching
├── common/       # Shared API exceptions and error responses
├── config/       # Local frontend CORS configuration
├── health/       # Health endpoint
└── job/          # Job catalogue and job APIs

frontend/
├── index.html
└── src/           # React application and responsive styles
```

## 3. Resume and scoring lifecycle

1. A student creates a candidate record and career profile.
2. The browser sends a PDF, DOCX or DOC file as multipart form data.
3. The API validates the file extension, detected media type and 5 MB size limit.
4. Apache Tika extracts readable text. The original file bytes are not persisted in this milestone.
5. The extracted text is stored with resume metadata in the career profile.
6. A first-pass analyser identifies terms from a curated skill catalogue and detects common resume sections.
7. The readiness service calculates a transparent 100-point score using skills, academics, projects, experience, resume completeness and certifications.
8. The recommendation service compares detected skills in active job descriptions with student profile and resume evidence, then returns ranked roles and skill gaps.

The current analyser and matcher are deterministic. A generative AI provider can be introduced behind a dedicated service interface in a later milestone. Students must review extracted details; neither the score nor match percentage is a hiring decision.

## 4. Request lifecycle

1. Spring MVC maps an HTTP request to a controller endpoint.
2. Jakarta Bean Validation checks request DTO fields.
3. The service layer enforces business rules and orchestrates analysis.
4. Spring Data JPA repositories read or write entities.
5. Controllers return response DTOs and appropriate HTTP status codes.

## 5. Current limitations and safety

- No authentication, login, password storage or student ownership checks.
- Resume text is stored in the H2 development database; avoid uploading real personal resumes.
- No OCR for scanned/image-only PDFs.
- The skill catalogue and matching logic are first-pass heuristics, not semantic AI matching.
- H2 is in-memory; persistent MySQL and Flyway migrations are not configured.
- Local CORS currently allows the Vite development origin only.
- The application is a portfolio simulation, not a production recruitment service.

## 6. Error handling

The shared REST exception handler returns structured JSON for:
- Missing resources (404).
- Duplicate resources and invalid workflow states (409).
- Invalid file content and request validation failures (400).

Unexpected internal errors are left to Spring's default error handling. Production hardening should include sanitised logging and avoid exposing internal exception details.

## 7. Testing and CI

GitHub Actions runs:
- Java 17 Maven `clean verify`.
- Node.js 20 frontend dependency installation and Vite production build.

Tests cover the existing placement workflow, candidate validation, career profile API, readiness score rubric and job skill-overlap matching. New features should include focused tests before being considered complete.
