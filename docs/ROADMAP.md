# Development Roadmap

**Project:** SR University Placement Portal  
**Status:** Backend MVP implemented; MySQL profile and initial Flyway schema added. Authentication and frontend remain outstanding.

Work is completed milestone by milestone. A feature is marked complete only after implementation and relevant verification.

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
- [x] Configure CI to run on pushes to main and the SRU development branch, and on pull requests to main.
- [x] Verify the latest development-branch workflow run (successful on 2026-12-03).

## Milestone 2 — Persistence and domain model
- [x] Add Spring Data JPA.
- [x] Configure H2 in-memory database for development and CI.
- [x] Implement candidate, job and job-application entities.
- [x] Implement repositories and relationships.
- [x] Add unique email and candidate/job application constraints.
- [x] Test persistence through API integration tests.
- [x] Add optional, clearly labelled fictional demo opportunities and a focused seed-data test.
- [x] Add MySQL driver and environment-based MySQL profile.
- [x] Add initial Flyway migration for candidate, job and application tables.
- [ ] Verify the MySQL profile against a live MySQL instance.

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
- [ ] Implement verified identity sign-in (Google and mobile OTP provider integration).
- [ ] Link multiple verified sign-in methods to one identity-provider account.
- [ ] Verify student registration against a placement-office-approved SRU student registry.
- [ ] Provision recruiter and placement-officer roles through controlled approval, never public self-selection.
- [ ] Enforce role and resource ownership on profile, job and application routes.
- [ ] Test unauthenticated, forbidden and authorised requests.

## Milestone 6 — Frontend and user experience
- [ ] Build a responsive React + TypeScript application.
- [ ] Build student dashboard, profile, opportunities and application tracking.
- [ ] Build recruiter dashboard, job publishing and applicant review.
- [ ] Build placement-office dashboard, student registry, approvals and reports.
- [ ] Add accessible loading, empty, validation and error states.

## Milestone 7 — Quality and delivery
- [x] Standardise validation, not-found, duplicate and workflow error responses.
- [x] Add REST API documentation.
- [x] Add integration tests for the core candidate-to-hire workflow.
- [x] Configure GitHub Actions for the development branch and main.
- [x] Verify the latest development-branch CI run.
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

## Current progress snapshot

| Area | Status |
|---|---|
| Repository foundation | Complete |
| Spring Boot API and core domain | Implemented |
| Candidate, job and application APIs | Implemented |
| Demo vacancy seed data | Implemented; focused test added |
| Development-branch CI | Latest run passed |
| H2 development database | Implemented |
| MySQL profile and initial Flyway migration | Added; live MySQL verification pending |
| Authentication and role enforcement | Not implemented |
| React frontend and dashboards | Not implemented |
| Production deployment and hardening | Not implemented |
