# Campus Placement Management System

A Java-based campus recruitment platform designed to help students discover opportunities, apply for jobs, and track application progress while recruiters manage job postings and candidate applications.

> **Project status:** Planning and foundation phase. Features described here are planned unless explicitly marked as implemented. This repository is being developed incrementally, with implementation, testing, and documentation updated as each milestone is completed.

## Project goals

- Provide separate experiences for students/candidates and recruiters.
- Centralise job listings and applications.
- Track application status through a clear recruitment workflow.
- Apply role-based access control to protected operations.
- Build a maintainable REST API backed by a relational database.
- Include automated tests and clear setup instructions as development progresses.

## Planned technology stack

| Area | Technology |
|---|---|
| Language | Java 17 |
| Backend framework | Spring Boot |
| API style | REST |
| Persistence | Spring Data JPA |
| Database | MySQL |
| Security | Spring Security and JWT (planned; subject to implementation review) |
| Build | Maven |
| Testing | JUnit 5 and Spring Boot Test |
| API verification | Postman or equivalent |

Exact dependency versions and configuration will be recorded in the project build files.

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

The structure below is the intended layout; it will be created and refined as implementation proceeds.

```text
campus-placement-management/
├── docs/
│   ├── ARCHITECTURE.md
│   ├── DATABASE.md
│   ├── FEATURES.md
│   └── ROADMAP.md
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   └── test/
├── .gitignore
├── pom.xml
└── README.md
```

## Getting started

The application is not yet ready to run. Setup instructions will be added after the initial Spring Boot application, database configuration, and first test have been implemented and verified.

Planned prerequisites:
- JDK 17
- Maven (or the Maven Wrapper)
- MySQL 8+
- Git

Never commit database passwords, JWT signing keys, API tokens, or other secrets. Local secrets should be supplied through environment variables or an untracked local configuration file.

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

This project is in its foundation phase. The documents describe intended requirements and design, not proof that those features are already implemented. Completed functionality will be listed here as it is built and verified.

## License

A project license will be selected and added before redistributing this repository's code. Third-party reference material, if used, will retain its required attribution and license notices.
