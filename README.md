# Campus Placement Management System

A Java 17 and Spring Boot REST API for a campus recruitment platform. Candidates can maintain profiles, discover job listings, and submit applications. The current MVP also supports basic job and application workflow management.

> **Project status:** Core MVP implemented for candidate profiles, job listings, and applications. The latest GitHub Actions build and all four automated tests passed. Authentication, recruiter accounts, MySQL deployment configuration, and production hardening are not implemented yet.

## Implemented features

- Java 17, Spring Boot 3.5.0 and Maven.
- REST API with feature-oriented controller, service, repository and entity layers.
- Candidate profile create, list, retrieve and update endpoints.
- Job create, list, retrieve, update and close endpoints.
- Application submission and application lists by candidate or job.
- Duplicate candidate/job application prevention.
- Application status workflow with validated transitions.
- Request validation and consistent JSON error responses.
- Spring Data JPA with an H2 in-memory development database.
- GitHub Actions CI running Maven `clean verify` on pushes and pull requests.

## Technology stack

| Area | Technology |
|---|---|
| Language | Java 17 |
| Backend framework | Spring Boot 3.5.0 |
| API | Spring Web / REST |
| Persistence | Spring Data JPA / Hibernate |
| Development database | H2 in-memory |
| Build | Maven |
| Validation | Jakarta Bean Validation |
| Testing | JUnit 5, Spring Boot Test, MockMvc |
| CI | GitHub Actions |

MySQL and schema migration tooling are planned for a later persistence milestone. H2 is currently used so the MVP can run without installing a database.

## API overview

Base URL: `http://localhost:8080`

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/v1/health` | Health check |
| POST | `/api/v1/candidates` | Create candidate |
| GET | `/api/v1/candidates` | List candidates |
| GET | `/api/v1/candidates/{id}` | Get candidate |
| PUT | `/api/v1/candidates/{id}` | Update candidate |
| POST | `/api/v1/jobs` | Create job |
| GET | `/api/v1/jobs` | List active jobs |
| GET | `/api/v1/jobs/{id}` | Get job |
| PUT | `/api/v1/jobs/{id}` | Update job |
| PATCH | `/api/v1/jobs/{id}/close` | Close job |
| POST | `/api/v1/applications` | Apply for job |
| GET | `/api/v1/applications/candidate/{id}` | List candidate applications |
| GET | `/api/v1/applications/job/{id}` | List job applicants |
| PATCH | `/api/v1/applications/{id}/status` | Update application status |

See [docs/API.md](docs/API.md) for request examples, response details, workflow transitions and known limitations. A ready-to-import [Postman collection](postman/Campus-Placement-Management.postman_collection.json) is also included.

## Application workflow

`APPLIED → UNDER_REVIEW → SHORTLISTED → HIRED`

Applications may also be rejected or withdrawn where the transition rules allow it. Terminal statuses cannot be moved to another status.

## Run locally

Prerequisites:
- JDK 17
- Apache Maven 3.9+
- Git

Clone and enter the repository:

```bash
git clone https://github.com/kadaridhaman22/campus-placement-management.git
cd campus-placement-management
```

Run tests:

```bash
mvn clean verify
```

Start the API:

```bash
mvn spring-boot:run
```

Check the health endpoint:

```bash
curl http://localhost:8080/api/v1/health
```

The H2 database is in memory and is created automatically by the application. Data is reset when the application stops. No database password or production secret is required for this development setup.

## Repository structure

```text
src/main/java/com/dhaman/campusplacement/
├── application/   # Application entity, status, API, service and repository
├── candidate/     # Candidate entity, DTOs, API, service and repository
├── common/        # Shared exceptions and API error handling
├── health/        # Health endpoint
└── job/           # Job entity, DTOs, API, service and repository

src/test/java/com/dhaman/campusplacement/
├── PlacementWorkflowIntegrationTest.java
└── health/HealthControllerTest.java
```

## Automated verification

The latest successful CI run executed:
- 5 application workflow integration tests.
- 1 health endpoint test.
- Maven `clean verify` on Java 17.

All 6 tests passed with 0 failures and 0 errors.

[View GitHub Actions](https://github.com/kadaridhaman22/campus-placement-management/actions)

## Planned next milestones

- Authentication, password hashing and role-based authorisation.
- Recruiter accounts and job ownership.
- MySQL configuration through environment variables.
- Flyway database migrations.
- Pagination, filtering and search.
- Additional security, privacy and integration tests.

## Important security limitations

This is an educational MVP, not a production-ready recruitment platform. The API currently has no login, authentication, role checks or ownership checks. Candidate and job endpoints are publicly accessible. Do not use real personal data or deploy it publicly until these controls and production database configuration are added.

## Documentation

- [Feature requirements](docs/FEATURES.md)
- [Architecture overview](docs/ARCHITECTURE.md)
- [Database design](docs/DATABASE.md)
- [REST API reference](docs/API.md)
- [Development roadmap](docs/ROADMAP.md)

## License

No project-wide license has been selected for this repository yet. The separate reference fork contains third-party MIT-licensed code; its copyright and license notice must be retained if any of that code is reused. The current implementation in this repository has been written separately.
