# SR University Placement Portal

A campus recruitment platform for **SR University**. The repository contains a Java 17 / Spring Boot backend and a React + TypeScript web application for students, recruiters and the placement office.

## Implemented capabilities

### Backend
- Candidate profiles, job listings and application workflow.
- Firebase ID-token validation using the Firebase public JWK set.
- Database-backed portal roles: STUDENT, RECRUITER and PLACEMENT_OFFICER.
- Student activation against a placement-office-managed SRU registry, requiring a verified email match.
- Firebase UID-to-candidate profile linking.
- Authenticated student profile and application endpoints.
- Recruiter company provisioning and recruiter-owned vacancies.
- Recruiters can read applicants and update application statuses only for their own vacancies.
- Placement officers can manage student registry and provision recruiter accounts.
- H2 local profiles and opt-in MySQL + Flyway migrations.

### Web application
- Google sign-in and SMS phone OTP sign-in using Firebase Authentication.
- Link Google and phone sign-in to one Firebase identity.
- Student onboarding, dashboard, opportunity search, apply flow, application tracker and profile.
- Recruiter dashboard, vacancy creation, vacancy management and applicant review.
- Placement officer dashboard, approved student registry and recruiter provisioning.

The frontend is source-complete for the current API milestone, but still needs configuration with a real Firebase project and a deployed backend before real users can sign in.

## Technology

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 3.5, Spring Security |
| Authentication | Firebase Authentication ID tokens |
| Persistence | Spring Data JPA |
| Local development | H2 |
| Persistent database | MySQL |
| Schema migrations | Flyway |
| Frontend | React 19, TypeScript, Vite 8 |
| CI | GitHub Actions — Maven verify and frontend type-check/build |

## Important security profiles

The default profile uses H2 and permits unauthenticated requests for local API exercises. It is **not safe to expose publicly** and must not be used with real student records.

Use the Firebase profile for local testing of the authentication and role boundary:

    export SPRING_PROFILES_ACTIVE=firebase
    export FIREBASE_PROJECT_ID='your-firebase-project-id'
    export APP_SECURITY_BOOTSTRAP_PLACEMENT_OFFICER_UIDS='first-placement-officer-firebase-uid'
    mvn spring-boot:run

The configured Firebase UID becomes the first Placement Officer trust root. Keep it in the runtime environment, never in source control. Once the placement officer is established, subsequent roles are looked up from the portal database.

For a persistent MySQL deployment, activate the mysql profile and set DB_URL, DB_USERNAME, DB_PASSWORD, FIREBASE_PROJECT_ID and APP_SECURITY_BOOTSTRAP_PLACEMENT_OFFICER_UIDS. Flyway applies V1 and V2 migrations. Hibernate validates the schema rather than modifying it.

Example:

    export SPRING_PROFILES_ACTIVE=mysql
    export DB_URL='jdbc:mysql://localhost:3306/sru_placement?createDatabaseIfNotExist=true&serverTimezone=UTC'
    export DB_USERNAME='your_mysql_user'
    export DB_PASSWORD='your_password'
    export FIREBASE_PROJECT_ID='your-firebase-project-id'
    export APP_SECURITY_BOOTSTRAP_PLACEMENT_OFFICER_UIDS='first-placement-officer-firebase-uid'
    mvn spring-boot:run

A live MySQL instance is not provisioned by this repository; the MySQL migration path still needs an integration run against a configured database before production use.

## Firebase web setup

1. Create a Firebase project and register a Web App.
2. In Firebase Authentication, enable Google and Phone sign-in.
3. Add the deployment domain (and localhost for development) to the authorised domains.
4. Copy frontend/.env.example to frontend/.env.local.
5. Set the Firebase Web App API key, auth domain, project ID and app ID in that local file.
6. Keep service-account JSON and private keys out of the frontend and Git.

A signed-in user can link the other sign-in provider to the current Firebase user. The backend identifies the account by Firebase UID, not by matching an unverified email address or phone number.

Student activation requires the user's verified Firebase email to match the email on their approved SRU student-registry record. A phone-only user should link a Google identity with the verified university email before student activation. Phone-only account linking does not bypass student-record verification.

## Run the frontend

Requirements: Node.js 24.12 or newer and npm.

    cd frontend
    npm install
    cp .env.example .env.local
    # Edit .env.local with Firebase Web App values.
    npm run dev

The development server runs at http://localhost:5173. The backend must be available at the API URL configured in VITE_API_BASE_URL (defaults to http://localhost:8080).

## Run backend tests

Prerequisites: JDK 17 and Maven 3.9+.

    mvn clean verify

The GitHub Actions workflow runs Maven verification and the frontend TypeScript/production build on pushes to main and the SRU development branch, and on pull requests to main.

## API overview

Base URL: http://localhost:8080

| Method | Endpoint | Purpose |
|---|---|---|
| GET | /api/v1/health | Public health check |
| GET | /api/v1/jobs | Public active vacancy listing |
| GET | /api/v1/jobs/mine | Recruiter-owned vacancy list |
| POST | /api/v1/auth/register/student | Claim an approved student record |
| GET | /api/v1/auth/me | Current portal account status |
| GET / PUT | /api/v1/candidates/me | Student's own profile |
| POST /api/v1/applications/me | Apply as the authenticated student |
| GET | /api/v1/applications/me | Student's application history |
| GET | /api/v1/applications/job/{id} | Applicants for an owned vacancy |
| PATCH | /api/v1/applications/{id}/status | Update application status |
| GET / POST | /api/v1/admin/student-registry | Placement officer registry management |
| POST | /api/v1/admin/recruiters | Provision a recruiter account |

Protected routes require Authorization: Bearer <Firebase ID token>. The exact request contracts are in docs/API.md.

## Demo data

Three clearly labelled fictional sample vacancies are seeded only in the local H2 development/Firebase profiles when the jobs table is empty. They are not real employers, openings, salary offers or SRU placement announcements. The MySQL profile disables demo data.

## Current limitations / deployment prerequisites

- A real Firebase project must be configured (Google and Phone sign-in methods, authorised domains, project ID and client app values).
- The first placement officer's Firebase UID must be supplied securely as an environment variable.
- The approved SRU student registry must be populated by an authorised placement officer using verified university records.
- MySQL and Flyway migrations need a live-database integration verification.
- No production frontend/backend deployment is configured.
- Resume/CV upload, notifications, advanced eligibility rules, job deadlines, pagination/report exports and audit history remain future milestones.
- The default development profile is deliberately unauthenticated; use the firebase or mysql profile for authentication-boundary testing.

## Repository structure

    src/main/java/com/dhaman/campusplacement/
      application/   Application entity, status, API, service and repository
      candidate/     Candidate profile API and persistence
      common/        Shared errors and exception handling
      config/        Local demo data
      health/        Health endpoint
      job/           Job API and persistence
      security/      Firebase JWT validation, roles, student registry and admin APIs
    src/main/resources/
      application.properties
      application-firebase.properties
      application-mysql.properties
      db/migration/  Flyway schema migrations
    frontend/
      src/           React application, Firebase client, API client and styles
      .env.example   Firebase browser configuration template
    docs/            API, architecture, database, features and roadmap

## Documentation

- docs/API.md — endpoint contracts, authentication and workflow.
- docs/ARCHITECTURE.md — backend and frontend architecture.
- docs/DATABASE.md — entity model and migration notes.
- docs/FEATURES.md — product behaviour and acceptance criteria.
- docs/ROADMAP.md — verified implementation status.

This is an original portfolio project. Third-party code and assets added later must retain their applicable licence and attribution. A project-wide licence has not yet been selected.
