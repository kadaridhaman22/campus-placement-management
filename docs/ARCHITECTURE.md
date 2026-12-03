# Architecture Overview

**Status:** Spring Boot REST API, Firebase resource-server security, data-backed roles, approved-student onboarding, recruiter ownership and a React/TypeScript client are implemented on the development branch. External Firebase and MySQL configuration and end-to-end deployment remain.

## High-level design

    Browser (React + TypeScript)
          |
          | Firebase ID token over HTTPS
          v
    Spring Security Resource Server
          | verifies RS256 signature, issuer, audience and token claims
          | resolves Firebase UID to portal role
          v
    REST Controllers
          |
          v
    Service Layer
          | business rules, ownership checks and state transitions
          v
    Spring Data JPA Repositories
          |
          v
    H2 (local) or MySQL (persistent profile)

## Identity model

Firebase Authentication owns the external sign-in credentials. Google and mobile phone providers can be linked in the Firebase client to one Firebase user. The backend uses the stable Firebase UID (JWT subject) as the identity key and never grants access from a client-supplied user ID or an unverified email match.

The Spring Boot API validates Firebase ID tokens against the configured project:
- RS256 signature through Google's published Firebase public JWK set.
- Issuer must be https://securetoken.google.com/{projectId}.
- Audience must contain the configured Firebase project ID.
- Subject must be present and non-empty.
- auth_time must exist and not be in the future.
- Standard timestamp validation is applied by Spring Security.

Portal roles are persisted in portal_users and resolved at request time. An environment-configured Firebase UID may bootstrap the first placement officer. Public users cannot choose their role.

## Student registration

1. Student signs in through Firebase.
2. Student submits the SRU student number to the authenticated registration endpoint.
3. Backend loads the active placement-office-approved registry row.
4. Backend requires a verified Firebase email matching the registry university email.
5. Backend atomically claims the registry row for the Firebase UID, creates a STUDENT role and links/creates the candidate profile.
6. Subsequent student profile and application routes derive the candidate from the authenticated UID.

A phone-only identity should link a verified university-email provider before claiming a student record. This is an intentional proof-of-identity requirement.

## Recruiter and placement roles

- A placement officer provisions recruiter accounts using a Firebase UID and approved company name.
- Recruiter role is resolved from the persistent account row.
- Recruiter job creation takes company identity from the provisioned account, not from the request body.
- Job ownership is saved against the creating Firebase UID.
- Recruiters can manage only their own vacancies and their applicants.
- Placement officers have cross-company administrative scope.

## Data model

See docs/DATABASE.md. Main entities:
- candidates
- jobs
- job_applications
- portal_users
- student_registry

Flyway V1 establishes the original placement schema. V2 adds Firebase UID/ownership columns and account/registry tables.

## Runtime profiles

- Default: H2 development mode for original API exercises; permit-all security. Not for public exposure or real student data.
- firebase: H2 in-memory database plus Firebase JWT validation and role enforcement.
- mysql: MySQL, Flyway migrations, Hibernate schema validation, Firebase JWT validation and demo data disabled.

The Firebase Web App configuration, Firebase project ID, initial placement-officer UID and DB credentials are runtime environment values. No secrets belong in Git.

## Frontend design

The frontend is a Vite + React + TypeScript single-page application. It includes:
- Firebase Google and SMS phone authentication.
- Provider linking for a single Firebase account.
- Student onboarding, dashboard, opportunities, applications and profile.
- Recruiter vacancy and applicant workspace.
- Placement office registry and recruiter-account workspace.

The client obtains a Firebase ID token and sends it in the Authorization header. The server makes all access-control decisions.

## Known delivery gaps

- Live Firebase project configuration and end-to-end identity tests.
- Live MySQL migration verification.
- Automated frontend build CI verification.
- Resume file storage, notifications, eligibility rules, reporting and deployment.
