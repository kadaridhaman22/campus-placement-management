# Database Design

**Status:** Candidate, job and application tables are implemented with JPA. H2 remains the default for development and tests. An opt-in MySQL profile and Flyway V1 migration are included.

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

## 4. H2 development and test database

The default application configuration uses an H2 in-memory database:

- Database URL: `jdbc:h2:mem:placementdb`
- Hibernate schema mode: `create-drop`
- Flyway is disabled for this profile.
- Tables are generated from JPA entities when the application starts.
- Data is lost when the application stops.

## 5. MySQL profile and Flyway

Activate the MySQL profile with `SPRING_PROFILES_ACTIVE=mysql`. Configure:

- `DB_URL`: JDBC URL (defaults to local `sru_placement` database).
- `DB_USERNAME`: database user.
- `DB_PASSWORD`: database password.

The MySQL profile:
- Uses the MySQL Connector/J driver.
- Enables Flyway migrations from `classpath:db/migration`.
- Uses Hibernate `ddl-auto=validate` so Hibernate checks the schema without modifying it.
- Disables fictional demo vacancy seeding by default.

Migration `V1__create_placement_schema.sql` creates the candidates, jobs and job_applications tables, unique constraints, foreign keys and query-supporting indexes. Future schema changes must be added as new versioned migration files; do not edit a migration after it has been applied to a shared database.

## 6. Planned production model

The next persistence phase will:
- Introduce user accounts and candidate/recruiter roles.
- Add recruiter ownership to job listings.
- Add audit timestamps and indexes based on actual query patterns.
- Extend candidate profiles with verified SRU student registry details.

The current simplified candidate entity is not an authenticated user account. Authentication and role enforcement are not implemented.
