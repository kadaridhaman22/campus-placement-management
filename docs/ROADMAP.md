# Development Roadmap

**Project:** Campus Placement Management System  
**Status:** Core learning MVP implemented; security and production persistence are next.

Work is completed milestone by milestone. Dates are intentionally not promised; progress depends on implementation and verification.

## Milestone 0 — Repository foundation
- [x] Establish project overview and scope.
- [x] Document planned features.
- [x] Document proposed architecture.
- [x] Document initial database model.
- [x] Create an incremental development roadmap.
- [x] Add project build configuration and source package structure.
- [x] Add ignore rules for generated files, IDE settings, and local secrets.

## Milestone 1 — Spring Boot application
- [x] Create a Java 17 Spring Boot Maven application.
- [x] Add application entry point and safe defaults.
- [x] Add a basic health endpoint and automated test.
- [x] Add GitHub Actions workflow for Maven verification.
- [x] Confirm CI passes on Java 17.

## Milestone 2 — Persistence and domain model
- [x] Add Spring Data JPA.
- [x] Configure H2 in-memory database for development and CI.
- [x] Implement candidate, job and job-application entities.
- [x] Implement repositories and relationships.
- [x] Add unique email and candidate/job application constraints.
- [x] Test persistence through API integration tests.
- [ ] Configure MySQL using environment variables.
- [ ] Add Flyway schema migrations and production database profile.

## Milestone 3 — Candidate and job management
- [x] Create, list, retrieve and update candidate profiles.
- [x] Enforce unique candidate email.
- [x] Create, list, retrieve and update job listings.
- [x] Close jobs and prevent new applications to closed jobs.
- [ ] Add job search, filters, sorting and pagination.
- [ ] Add recruiter ownership of job listings.

## Milestone 4 — Applications
- [x] Submit an application.
- [x] Prevent duplicate applications at service and database levels.
- [x] List applications by candidate.
- [x] List applicants by job.
- [x] Implement permitted application status transitions.
- [x] Reject invalid transitions from terminal statuses.
- [ ] Add candidate withdrawal endpoint with ownership checks.
- [ ] Add cover letter and CV/document support.

## Milestone 5 — Authentication and authorisation
- [ ] Implement candidate and recruiter registration.
- [ ] Hash passwords securely.
- [ ] Implement login and token-based authentication.
- [ ] Enforce candidate and recruiter roles.
- [ ] Enforce resource ownership on profile, job and application routes.
- [ ] Test unauthenticated, forbidden and authorised requests.

## Milestone 6 — Quality and delivery
- [x] Standardise validation, not-found, duplicate and workflow error responses.
- [x] Add REST API documentation.
- [x] Add integration tests for the core candidate-to-hire workflow.
- [x] Run automated build and tests through GitHub Actions.
- [ ] Add API pagination and broader edge-case coverage.
- [ ] Review security, privacy and production configuration.
- [ ] Add deployment instructions and operational health checks.

## Definition of done

A feature is complete only when:
1. Its behaviour is implemented.
2. Inputs and permissions are validated.
3. Relevant automated tests exist and pass.
4. API documentation is updated.
5. No credentials or secrets are committed.
6. The feature status is accurately reflected in the README.

## Development log

| Area | Status |
|---|---|
| Repository foundation | Complete |
| Spring Boot application and CI | Complete |
| Candidate profiles | Implemented; CI passed |
| Job management | Core operations implemented; CI passed |
| Applications | Core workflow implemented; CI passed |
| Authentication and authorisation | Not started |
| MySQL and migrations | Not started |
| Production hardening | Not started |
