# Database Design

**Status:** Candidate, job, application and career profile data are implemented with JPA. Local development uses in-memory H2; Docker Compose uses file-backed H2. MySQL/PostgreSQL production configuration and versioned migrations remain planned.

## 1. Implemented entities

### candidates

| Column | Java field | Notes |
|---|---|---|
| id | id | Generated primary key |
| full_name | fullName | Required, max 120 characters |
| email | email | Required, unique, max 180 characters |
| phone | phone | Optional, max 30 characters |
| graduation_year | graduationYear | Optional |

### jobs

| Column | Java field | Notes |
|---|---|---|
| id | id | Generated primary key |
| title | title | Required, max 120 characters |
| company | company | Required, max 120 characters |
| location | location | Required, max 120 characters |
| description | description | Required, max 4000 characters |
| salary_range | salaryRange | Optional, max 100 characters |
| active | active | Defaults to true |
| created_at | createdAt | Set when the record is created |

### job_applications

| Column | Java field | Notes |
|---|---|---|
| id | id | Generated primary key |
| candidate_id | candidate | Required many-to-one relation to candidates |
| job_id | job | Required many-to-one relation to jobs |
| status | status | Enum stored as text; defaults to APPLIED |
| applied_at | appliedAt | Set when the record is created |

## 2. Relationships

```text
candidates (1) -------- (many) job_applications
jobs       (1) -------- (many) job_applications
```

- One candidate can submit applications to multiple jobs.
- One job can receive applications from multiple candidates.
- Each application belongs to exactly one candidate and one job.

## 3. Implemented integrity rules

- Candidate email is unique.
- A candidate can apply to a given job only once; a composite unique constraint protects the pair.
- Applications require an existing candidate and an existing job.
- New applications are accepted only while a job is active.
- Application status changes are checked by the service layer.

## 4. Current database configuration

The default local application profile uses an H2 in-memory database:

- Database URL: `jdbc:h2:mem:placementdb`
- Hibernate schema mode: `create-drop`
- Tables are generated from JPA entities when the application starts.
- Data is lost when the application stops.\n\nThe Docker Compose demo overrides the datasource to a file-backed H2 database stored in the `careerflow-data` named volume. This survives container restarts but is still a demo setup, not a production database.

H2 is used for quick local development and automated tests. It is not the intended production database.

## 5. Planned production model

The next persistence phase will:
- Configure MySQL through environment variables.
- Add Flyway versioned migrations.
- Introduce user accounts and candidate/recruiter roles.
- Add recruiter ownership to job listings.
- Add audit timestamps and indexes based on actual query patterns.

The earlier logical design for users, recruiter profiles and candidate profiles will be revisited before authentication is implemented. The current simplified candidate entity is not yet an authenticated user account.
