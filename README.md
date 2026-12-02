# Campus Placement Management System

A Java-based campus recruitment platform designed to help students discover opportunities, apply for jobs, and track application progress while recruiters manage job postings and candidate applications.

> **Project status:** Initial Spring Boot scaffold implemented and verified by a successful GitHub Actions build. The health endpoint and its automated web test are in place. The full recruitment features and database integration remain planned and are not yet implemented.

## Implemented so far

- Java 17 and Spring Boot Maven project.
- Spring Boot application entry point.
- Basic API health endpoint: `GET /api/v1/health`.
- Automated MVC test for the health endpoint.
- GitHub Actions workflow configured to run Maven verification on pushes and pull requests to `main`.
- Git ignore rules for build output, IDE files, and local secrets.

The first GitHub Actions run completed successfully: Maven `clean verify` passed on Java 17.

## Project goals

- Provide separate experiences for students/candidates and recruiters.
- Centralise job listings and applications.
- Track application status through a clear recruitment workflow.
- Apply role-based access control to protected operations.
- Build a maintainable REST API backed by a relational database.
- Include automated tests and clear setup instructions as development progresses.

## Technology

| Area | Technology |
|---|---|
| Language | Java 17 |
| Backend framework | Spring Boot 3.5.0 |
| API style | REST |
| Build | Maven |
| Testing | JUnit 5 and Spring Boot Test |
| CI | GitHub Actions |
| Planned persistence | Spring Data JPA and MySQL |
| Planned security | Spring Security and token-based authentication |

## Current API

### Health check

```http
GET /api/v1/health
```

Successful response:

```json
{
  "status": "UP"
}
```

This endpoint confirms that the web application can handle a request. It does not yet check database connectivity or the health of external services.

## Planned core features

### Student / candidate
- Register and sign in.
- Create and update a candidate profile.
- Browse and search job listings.
- Submit an application with a cover letter.
- View submitted applications and their statuses.
- Withdraw an application where the workflow permits it.

### Recruiter
- Register and sign in with a recruiter role.
- Create, edit, publish, and close job listings.
- View applicants for owned job listings.
- Update application statuses.

### Platform
- Validate incoming data.
- Enforce role-based permissions and resource ownership.
- Return consistent API errors.
- Prevent duplicate applications to the same job.
- Record relevant timestamps and status changes.

## Recruitment workflow

Planned application states:

`APPLIED → UNDER_REVIEW → SHORTLISTED → HIRED`

An application may instead be marked `REJECTED` or `WITHDRAWN` when the relevant transition is permitted. The final transition rules will be documented and tested during implementation.

## Repository structure

```text
campus-placement-management/
├── .github/
│   └── workflows/
│       └── ci.yml
├── docs/
│   ├── ARCHITECTURE.md
│   ├── DATABASE.md
│   ├── FEATURES.md
│   └── ROADMAP.md
├── src/
│   ├── main/
│   │   ├── java/com/dhaman/campusplacement/
│   │   │   ├── CampusPlacementApplication.java
│   │   │   └── health/HealthController.java
│   │   └── resources/application.properties
│   └── test/
│       └── java/com/dhaman/campusplacement/health/
│           └── HealthControllerTest.java
├── .gitignore
├── pom.xml
└── README.md
```

## Run locally

Prerequisites:
- JDK 17
- Apache Maven 3.9+
- Git

Clone the repository:

```bash
git clone https://github.com/kadaridhaman22/campus-placement-management.git
cd campus-placement-management
```

Run the automated tests:

```bash
mvn clean verify
```

Start the application:

```bash
mvn spring-boot:run
```

Then request the health endpoint:

```bash
curl http://localhost:8080/api/v1/health
```

The application currently does not require a database. MySQL configuration will be introduced in the persistence milestone. If you are working from a phone, the GitHub Actions workflow can run the build in GitHub's cloud after a push; local Maven commands require a Java/Maven environment.

## Documentation

- [Feature requirements](docs/FEATURES.md)
- [Architecture overview](docs/ARCHITECTURE.md)
- [Database design](docs/DATABASE.md)
- [Development roadmap](docs/ROADMAP.md)

## Development principles

1. Implement features in small, reviewable increments.
2. Keep business rules out of controllers.
3. Validate all user input on the server.
4. Enforce authorisation on the server, not only in the user interface.
5. Hash passwords using a suitable password encoder; never store plaintext passwords.
6. Keep secrets out of source control.
7. Add tests for business rules, permissions, and failure cases.
8. Update documentation to reflect what is actually implemented and tested.

## Project status

Only the scaffold and health-check endpoint are implemented at this stage. Candidate registration, recruiter accounts, job management, applications, database persistence, and authentication are still planned.

## License

No project-wide license has been selected for this repository yet. The separate reference fork contains third-party MIT-licensed code; its copyright and license notice must be retained if any of that code is reused. This repository's new scaffold has been written separately and does not copy that fork's implementation.
