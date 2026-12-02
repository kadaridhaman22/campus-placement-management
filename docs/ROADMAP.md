# Development Roadmap

**Project:** Campus Placement Management System  
**Status:** Foundation / planning

Work is completed milestone by milestone. Dates are intentionally not promised; progress depends on implementation and verification.

## Milestone 0 — Repository foundation
- [x] Establish project overview and scope.
- [x] Document planned features.
- [x] Document proposed architecture.
- [x] Document initial database model.
- [x] Create an incremental development roadmap.
- [ ] Add project build configuration.
- [ ] Add source and test package structure.
- [ ] Add contribution and ignore rules where appropriate.

## Milestone 1 — Spring Boot application
- [ ] Create a Java 17 Spring Boot Maven application.
- [ ] Add the minimum required dependencies.
- [ ] Add application entry point.
- [ ] Add environment-based configuration.
- [ ] Add a basic health endpoint.
- [ ] Add the first automated test.
- [ ] Verify the application builds and tests pass.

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
- [ ] Add CI workflow to build and test on pushes and pull requests.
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
| Repository planning documents | In progress |
| Spring Boot application | Not started |
| Persistence | Not started |
| Authentication | Not started |
| Job management | Not started |
| Applications | Not started |
| Quality and delivery | Not started |
