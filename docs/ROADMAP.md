# Development Roadmap

**Project:** SR University Placement Portal  
**Status:** Backend identity, registry, roles and core student/recruiter workflows implemented on the development branch. React frontend source added. Full Firebase project configuration, live MySQL verification, frontend integration build and deployment remain.

A feature is complete only when implemented and relevant automated checks pass.

## Milestone 0 — Repository foundation
- [x] Establish project overview, scope and documentation.
- [x] Configure Java 17 / Spring Boot Maven build.
- [x] Add ignore rules for local secrets and generated files.

## Milestone 1 — Backend foundation
- [x] Health endpoint and automated test.
- [x] Spring Web, validation and JPA.
- [x] GitHub Actions workflow for backend verification.

## Milestone 2 — Domain and persistence
- [x] Candidate, job and job-application entities and repositories.
- [x] Duplicate email and application prevention.
- [x] Application status transition rules.
- [x] H2 development/test profile.
- [x] MySQL configuration and Flyway V1 schema migration.
- [x] Flyway V2 account, student registry and ownership columns.
- [ ] Verify migrations against live MySQL.

## Milestone 3 — Authentication and authorisation
- [x] Spring Security resource-server integration.
- [x] Firebase ID-token JWT validation (signature, issuer, audience, subject and auth_time).
- [x] Persistent STUDENT, RECRUITER and PLACEMENT_OFFICER roles.
- [x] Configurable bootstrap placement-officer UID.
- [x] Student record claim requiring verified email match.
- [x] Candidate profile linking via Firebase UID.
- [x] Recruiter provisioning controlled by placement officer.
- [x] Student self-profile and application endpoints.
- [x] Recruiter ownership checks for vacancies and applicant workflows.
- [x] Tests for verified student onboarding and protected admin routes.
- [ ] Configure real Firebase client project and authorised domains.
- [ ] Add invitation/approval flow for recruiters.
- [ ] Add token revocation checks and further security hardening.

## Milestone 4 — Frontend
- [x] Create React + TypeScript + Vite application structure.
- [x] Add Firebase Google and phone OTP sign-in screens.
- [x] Add provider linking controls so both methods can share one Firebase UID.
- [x] Add student onboarding and role-specific dashboard views.
- [x] Add vacancy search, student application tracker, recruiter posting/applicant views, placement registry screens.
- [ ] Verify the frontend TypeScript and production build in CI.
- [ ] Configure Firebase Web App environment and test end-to-end sign-in.
- [ ] Add accessibility and mobile-browser testing.

## Milestone 5 — Placement product features
- [ ] Add eligibility rules and student/job criteria.
- [ ] Add job application deadlines and status timeline/audit history.
- [ ] Add resume upload with file type, size, malware and storage controls.
- [ ] Add notifications for application/status changes.
- [ ] Add placement analytics and downloadable reports.
- [ ] Add search filters, sorting and bounded pagination.

## Milestone 6 — Delivery and operations
- [x] Document backend, database, API and frontend setup.
- [x] Separate local development, Firebase H2 and MySQL profiles.
- [ ] Run the complete CI pipeline with backend and frontend jobs.
- [ ] Verify the MySQL migration path using a real MySQL service.
- [ ] Deploy backend and frontend with HTTPS and secret management.
- [ ] Add monitoring, backup, retention and privacy processes.
- [ ] Complete security review before using real student information.

## Current status snapshot

| Component | Status |
|---|---|
| Candidate/job/application backend | Implemented |
| Firebase JWT validation | Implemented; real project config pending |
| Portal roles and route authorisation | Implemented |
| Student registry and verified onboarding | Implemented |
| Recruiter ownership and applicant workflow | Implemented |
| React role-specific screens | Source added; CI build pending |
| Firebase Google / phone client | Source added; Firebase project setup pending |
| MySQL + Flyway | Migrations added; live MySQL test pending |
| Resume, notifications and reports | Planned |
| Deployment and production hardening | Planned |

## Definition of done

1. Behaviour implemented and documented.
2. Permission and ownership rules enforced server-side.
3. Relevant automated tests pass.
4. No credentials or real student records are committed.
5. CI and environment-specific configuration are verified.
