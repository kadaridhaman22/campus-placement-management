# CareerFlow Development Roadmap

**Project:** CareerFlow — student career guidance and placement-readiness portfolio  
**Target:** A well-engineered fresher portfolio project with a deliberately understandable architecture.

## Milestone 0 — Product direction and repository foundation
- [x] Student-centred product scope and feature boundaries.
- [x] Transparent readiness score dimensions and weights.
- [x] Dedicated feature branch; main branch remains untouched.

## Milestone 1 — Backend foundation
- [x] Java 17 and Spring Boot REST API.
- [x] Candidate and career-profile persistence using Spring Data JPA.
- [x] DTO validation and consistent API error responses.
- [x] Local development CORS and 5 MB multipart upload limit.

## Milestone 2 — Resume analysis and scoring
- [x] PDF, DOCX and legacy DOC text extraction with Apache Tika.
- [x] File extension, detected content type and file size validation.
- [x] Deterministic skill and common-section detection.
- [x] Transparent 100-point readiness score and score breakdown.
- [x] Optional Gemini resume-analysis provider with bounded input and deterministic fallback.
- [ ] OCR for scanned/image-only resumes (stretch feature; not required for the core demo).

## Milestone 3 — Job recommendations
- [x] Synthetic sample job catalogue.
- [x] Deterministic skill overlap, ranked matches, matched skills and skill gaps.
- [x] Explanation of why each role is recommended.
- [ ] Advanced filters and semantic matching (stretch feature; current transparent matcher is intentional).
- [ ] Evaluation against a larger curated resume/job dataset.

## Milestone 4 — Student web experience
- [x] React 18 and Vite student dashboard.
- [x] Student onboarding and profile editing.
- [x] Resume upload, analysis, readiness and job match views.
- [x] Responsive layout and resume deletion action.
- [ ] Browser-based end-to-end and accessibility review.

## Milestone 5 — Persistence and deployment foundation
- [x] H2 in-memory local development configuration.
- [x] PostgreSQL production profile with environment-based credentials.
- [x] Flyway V1 schema migration and Hibernate schema validation.
- [x] Separate PostgreSQL Docker Compose stack with persistent volume and health check.
- [x] Align resume text mapping with PostgreSQL TEXT storage.
- [ ] Execute the PostgreSQL Compose stack against a real local Docker engine and verify startup/migration end-to-end.

## Milestone 6 — Security and data protection
- [ ] Authentication and secure student sessions.
- [ ] Enforce student ownership for profile, resume, score, recommendations and application endpoints.
- [ ] Protect recruiter/admin-only job management and application status changes.
- [ ] Rate limiting, production CORS, security headers and retention policy.
- [x] Resume deletion endpoint clears extracted text and metadata; account deletion is not implemented.

## Milestone 7 — Portfolio quality and delivery
- [x] README, API reference, architecture, scoring rubric, product vision, database notes and local demo guide.
- [ ] Final browser walkthrough with screenshots.
- [ ] Complete regression and security review.
- [ ] Final CI pass on the exact release candidate commit.
- [ ] Record a short demo and prepare interview explanation.

## Definition of done

A feature is complete only when implementation, input validation, failure handling, automated tests and documentation are present. A deployment feature also needs a real startup/migration smoke test. A checkbox is not marked complete based on code being added alone.

## Current verification

The feature branch has a successful GitHub Actions run for commit `7d1b69d59bdd17a237abdf762f2b2d9b32bc4fcc`. The workflow runs Java 17 Maven verification, a Node.js 20 frontend production build and backend/frontend Docker image builds. The PostgreSQL production Compose stack has been added but has not yet been executed in a Docker environment. Authentication and student ownership enforcement remain the most important blocker before any public deployment. Gemini's no-key fallback is covered; a live provider smoke test requires a privately configured API key.
