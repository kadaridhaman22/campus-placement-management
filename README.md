# Campus Placement Management System

A Java 17 and Spring Boot REST API for a campus recruitment platform. Candidates can maintain profiles, discover job listings, and submit applications. The MVP supports candidate profiles, job listings, application lifecycle management, and relational persistence.

> **Project status:** Core backend MVP implemented. The repository now includes a Flyway-managed schema, PostgreSQL production profile, Docker image and Docker Compose setup. Authentication, recruiter accounts, ownership checks and production hardening remain outstanding. The latest verified CI run before the database migration passed all six existing automated tests; the migration changes are awaiting CI verification.

## Implemented features

- Java 17, Spring Boot 3.5.0 and Maven.
- REST API with feature-oriented controller, service, repository and entity layers.
- Candidate profile create, list, retrieve and update endpoints.
- Job create, list, retrieve, update and close endpoints.
- Application submission and application lists by candidate or job.
- Duplicate candidate/job application prevention at service and database levels.
- Application status workflow with validated transitions.
- Request validation and consistent JSON error responses.
- Spring Data JPA with H2 for local development and PostgreSQL for the production profile.
- Flyway versioned database migration; Hibernate validates the schema rather than silently creating it.
- Docker image built in a multi-stage build and run as a non-root user.
- Docker Compose orchestration for the API and persistent PostgreSQL volume.
- GitHub Actions CI running Maven `clean verify` on pushes and pull requests.

## Technology stack

| Area | Technology |
|---|---|
| Language | Java 17 |
| Backend framework | Spring Boot 3.5.0 |
| API | Spring Web / REST |
| Persistence | Spring Data JPA / Hibernate |
| Local database | H2 in-memory |
| Container database | PostgreSQL 17 |
| Schema management | Flyway |
| Build | Maven |
| Validation | Jakarta Bean Validation |
| Testing | JUnit 5, Spring Boot Test, MockMvc |
| Containerisation | Docker, Docker Compose |
| CI | GitHub Actions |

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

## Run locally with H2

Prerequisites: JDK 17 and Apache Maven 3.9+.

```bash
git clone https://github.com/kadaridhaman22/campus-placement-management.git
cd campus-placement-management
mvn clean verify
mvn spring-boot:run
```

The default profile uses an in-memory H2 database. Flyway creates the schema on startup and Hibernate validates entity mappings against it. H2 data is reset when the application stops.

## Run with Docker and PostgreSQL

Prerequisites: Docker Engine with the Compose plugin.

```bash
cp .env.example .env
```

Edit `.env` and replace the example database password with a long random value, then run:

```bash
docker compose up --build
```

The API starts on `http://localhost:8080`. PostgreSQL data is stored in the named `placement_postgres_data` volume. Flyway applies versioned migrations when the application starts. To stop the containers:

```bash
docker compose down
```

To delete the local database volume as well (destructive):

```bash
docker compose down -v
```

Do not commit the real `.env` file. The repository's `.gitignore` excludes it; `.env.example` contains placeholders only.

## Repository structure

```text
src/main/java/com/dhaman/campusplacement/
├── application/   # Application entity, status, API, service and repository
├── candidate/     # Candidate entity, DTOs, API, service and repository
├── common/        # Shared exceptions and API error handling
├── health/        # Health endpoint
└── job/           # Job entity, DTOs, API, service and repository

src/main/resources/
├── application.properties       # H2 development configuration
├── application-prod.properties  # Environment-driven PostgreSQL configuration
└── db/migration/                # Versioned Flyway SQL migrations

src/test/java/com/dhaman/campusplacement/
├── PlacementWorkflowIntegrationTest.java
└── health/HealthControllerTest.java
```

## Automated verification

The last verified CI run before the PostgreSQL/Flyway migration executed five application workflow integration tests and one health endpoint test: all six passed with zero failures or errors. The new migration and container configuration must pass the next CI run before being described as verified.

[View GitHub Actions](https://github.com/kadaridhaman22/campus-placement-management/actions)

## Remaining engineering milestones

- Authentication, secure password hashing and role-based authorisation.
- Recruiter accounts, job ownership and candidate data ownership.
- Pagination, filtering and search.
- More security, privacy, concurrency and integration tests.
- Deployment configuration, observability and operational documentation.

## Important security limitations

This is an educational backend MVP, not a production-ready recruitment platform. The API currently has no login, authentication, role checks or ownership checks. Candidate and job endpoints are publicly accessible. Do not use real personal data or deploy it publicly until these controls and production security configuration are implemented and independently verified.

## Documentation

- [Feature requirements](docs/FEATURES.md)
- [Architecture overview](docs/ARCHITECTURE.md)
- [Database design](docs/DATABASE.md)
- [REST API reference](docs/API.md)
- [Development roadmap](docs/ROADMAP.md)

## License

No project-wide license has been selected for this repository yet. The separate reference fork contains third-party MIT-licensed code; its copyright and license notice must be retained if any of that code is reused. The current implementation in this repository has been written separately.
