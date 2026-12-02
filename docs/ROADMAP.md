# Development Roadmap

**Project:** Campus Placement Management System  
**Status:** Initial Spring Boot scaffold implemented; feature development is next.

Work is completed milestone by milestone. Dates are intentionally not promised; progress depends on implementation and verification.

## Milestone 0 — Repository foundation
- [x] Establish project overview and scope.
- [x] Document planned features.
- [x] Document proposed architecture.
- [x] Document initial database model.
- [x] Create an incremental development roadmap.
- [x] Add project build configuration.
- [x] Add source and test package structure.
- [x] Add ignore rules for generated files, IDE settings, and local secrets.

## Milestone 1 — Spring Boot application
- [x] Create a Java 17 Spring Boot Maven application.
- [x] Add the minimum required dependencies.
- [x] Add application entry point.
- [x] Add safe application defaults without committed secrets.
- [x] Add a basic health endpoint.
- [x] Add the first automated web test.
- [x] Add GitHub Actions workflow for Maven verification on pushes and pull requests.
- [x] Confirm the first GitHub Actions run passes (Maven `clean verify` succeeded on Java 17).

## Milestone 2 — Persistence foundation
- [ ] Configure local MySQL connection using environment variables.
- [ ] Add schema migration support.
- [ ] Implement user and profile entities.
- [ ] Implement repositories.
- [ ] Add database constraints.
- [ ] Test persistence behaviour.

## Milestone 3 — Authentication and authorisation
- [ ] Implement registration.
- [ ] Implement login.
- [ ] Hash passwords securely.
- [ ] Add token-based authentication if retained in the final design.
- [ ] Enforce candidate and recruiter permissions.
- [ ] Test unauthenticated, forbidden, and valid requests.

## Milestone 4 — Job management
- [ ] Create and manage recruiter-owned jobs.
- [ ] Publish and close jobs.
- [ ] List and view published jobs.
- [ ] Add search, filters, sorting, and pagination.
- [ ] Test ownership and validation rules.

## Milestone 5 — Applications
- [ ] Submit an application.
- [ ] Prevent duplicate applications.
- [ ] List candidate applications.
- [ ] List applicants for recruiter-owned jobs.
- [ ] Implement permitted status transitions.
- [ ] Implement withdrawal rules.
- [ ] Test access control and workflow rules.

## Milestone 6 — Quality and delivery
- [ ] Standardise API error responses.
- [ ] Add API documentation.
- [ ] Expand unit and integration test coverage.
- [ ] Document local setup and example API requests.
- [ ] Review security and remove unsafe defaults.
- [ ] Record verified features and known limitations.

## Definition of done

A feature is complete only when:
1. Its behaviour is implemented.
2. Inputs and permissions are validated.
3. Relevant automated tests exist and pass.
4. API documentation is updated.
5. No credentials or secrets are committed.
6. The feature status is accurately reflected in the README.

## Development log

| Milestone | Status |
|---|---|
| Repository planning documents | Complete |
| Spring Boot scaffold and health endpoint | Implemented; first CI run passed |
| Persistence | Not started |
| Authentication | Not started |
| Job management | Not started |
| Applications | Not started |
| Quality and delivery | In progress |
