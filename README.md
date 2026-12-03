# SR University Placement Portal

A campus recruitment platform for **SR University**, starting with a Java 17 and Spring Boot REST API. The portal is intended to support student placement profiles, recruiter job listings, applications and placement workflows.

> **Current implementation status:** The repository contains a backend MVP for candidate profiles, jobs and applications. Core API integration tests and the health test are present. The development branch now runs its own GitHub Actions verification workflow. Authentication, recruiter accounts, MySQL persistence and the web frontend are not implemented yet.

## Product direction

The target system is a role-based placement portal for:
- **Students:** maintain placement profiles, browse eligible opportunities and track applications.
- **Recruiters:** publish openings and review applicants.
- **Placement administrators:** manage student placement activity, recruiter access and placement reporting.

These are target capabilities, not claims that every role or screen is already implemented.

## Implemented backend features

- Java 17, Spring Boot 3.5.0 and Maven.
- REST API using controller, service, repository and entity layers.
- Candidate profile create, list, retrieve and update endpoints.
- Job create, list, retrieve, update and close endpoints.
- Application submission and lists by candidate or job.
- Duplicate candidate/job application prevention.
- Application status workflow with validated transitions.
- Request validation and structured JSON error responses.
- Spring Data JPA with an H2 in-memory development database.
- Optional, clearly labelled fictional demo vacancies for local demonstrations.
- GitHub Actions CI running Maven `clean verify` on the main and SRU development branches.

## Demo data notice

When `app.demo-data.enabled=true`, the application inserts three **fictional demonstration opportunities** only when the jobs table is empty. They are not real vacancies, employers, salary offers or SR University placement announcements. The descriptions and salary ranges are explicitly illustrative.

Disable this feature in any non-demo environment with:

```properties
app.demo-data.enabled=false
```

Never present demo vacancies as genuine employer opportunities.

## Planned technology stack

| Layer | Target technology | Status |
|---|---|---|
| Backend | Java 17, Spring Boot | MVP implemented |
| API | Spring Web / REST | MVP implemented |
| Persistence | Spring Data JPA | MVP implemented with H2 |
| Production database | MySQL | Planned |
| Schema migrations | Flyway | Planned |
| Authentication | Spring Security / verified identity provider | Planned |
| Frontend | React, TypeScript | Planned |
| UI styling | Responsive component-based design | Planned |
| Testing | JUnit 5, Spring Boot Test, MockMvc | Backend tests implemented |
| CI | GitHub Actions | Configured for main and development branch |

## Current API overview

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

See [docs/API.md](docs/API.md) for request and response examples. Import the [Postman collection](postman/Campus-Placement-Management.postman_collection.json) to exercise the current API.

## Application workflow

`APPLIED → UNDER_REVIEW → SHORTLISTED → HIRED`

Rejection and withdrawal are also supported where the transition rules permit them. Terminal statuses cannot be changed.

## Run the current backend locally

Prerequisites:
- JDK 17
- Apache Maven 3.9+
- Git

Clone and enter the repository:

```bash
git clone https://github.com/kadaridhaman22/campus-placement-management.git
cd campus-placement-management
```

Run the automated tests:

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

The current development profile uses an H2 in-memory database. Data resets when the application stops.

## Repository structure

```text
src/main/java/com/dhaman/campusplacement/
├── application/   # Application entity, status, API, service and repository
├── candidate/     # Candidate profile CRUD API and persistence
├── common/        # Shared exceptions and API error handling
├── config/        # Local demo data configuration
├── health/        # Health endpoint
└── job/           # Job API and persistence
```

## Development roadmap

1. Review and harden the existing backend and its tests.
2. Add authentication, password hashing and role-based access for students, recruiters and placement administrators.
3. Add recruiter profiles, job ownership and student profile extensions.
4. Configure MySQL using environment variables and add Flyway migrations.
5. Add pagination, filtering, search and reporting endpoints.
6. Build the responsive React + TypeScript portal with role-specific dashboards.
7. Add end-to-end tests, deployment configuration and operational documentation.

## Security and data notice

The current MVP has no authentication, role checks or ownership enforcement. Do not deploy it publicly with real student, recruiter or placement data until these controls, privacy safeguards and production database configuration are implemented and tested. Never commit passwords, API keys, signing secrets or real student data.

## Documentation

- [Feature requirements](docs/FEATURES.md)
- [Architecture overview](docs/ARCHITECTURE.md)
- [Database design](docs/DATABASE.md)
- [REST API reference](docs/API.md)
- [Development roadmap](docs/ROADMAP.md)

## Project ownership and attribution

This repository is being developed as an original portfolio project. Any third-party code or assets introduced later must retain the applicable licence and attribution notices. A project-wide open-source licence has not yet been selected.
