# Database Design

**Status:** JPA entities and Flyway V1/V2 migrations are present. H2 is used for local/test profiles; the MySQL profile enables migrations and schema validation. Live MySQL integration has not yet been run.

## Tables

### candidates
| Column | Notes |
|---|---|
| id | Generated primary key |
| full_name | Required, max 120 |
| email | Required, unique, max 180 |
| phone | Optional, max 30 |
| graduation_year | Optional |
| firebase_uid | Nullable unique Firebase identity link (V2) |

### jobs
| Column | Notes |
|---|---|
| id | Generated primary key |
| title | Required, max 120 |
| company | Required, max 120 |
| location | Required, max 120 |
| description | Required, max 4000 |
| salary_range | Optional, max 100 |
| active | Defaults to true |
| created_at | Set at persistence time |
| created_by_firebase_uid | Nullable owner UID (V2) |

### job_applications
| Column | Notes |
|---|---|
| id | Generated primary key |
| candidate_id | Required foreign key to candidates |
| job_id | Required foreign key to jobs |
| status | Enum stored as text; defaults to APPLIED |
| applied_at | Set at persistence time |

A composite unique constraint prevents the same candidate from applying to the same job more than once.

### portal_users (V2)
Stores activated portal identities:
- firebase_uid — required unique Firebase UID.
- email — optional identity email.
- display_name — required display name.
- role — STUDENT, RECRUITER or PLACEMENT_OFFICER.
- company_name — used for recruiter accounts.
- active — can disable portal access.
- created_at — account creation time.

### student_registry (V2)
Stores the approved list of eligible SRU students:
- student_number — unique approved student identifier.
- full_name — official student name.
- university_email — unique verified university email.
- graduation_year — recorded graduation year.
- active — registry eligibility flag.
- claimed_by_firebase_uid — nullable unique Firebase UID that claimed the row.
- created_at — registry record creation time.

## Relationships

    candidates (1) -------- (many) job_applications
    jobs       (1) -------- (many) job_applications

Student identity links through candidates.firebase_uid and portal_users.firebase_uid. Registry ownership is retained in student_registry.claimed_by_firebase_uid. Recruiter ownership is stored on jobs.created_by_firebase_uid.

## Migrations

V1__create_placement_schema.sql creates candidates, jobs and job_applications, including the original relationships, unique constraints and indexes.

V2__add_firebase_accounts_and_student_registry.sql:
- Adds candidates.firebase_uid with a unique index.
- Adds jobs.created_by_firebase_uid and an owner index.
- Creates portal_users and student_registry, including unique identity and student-number constraints.

For shared databases, add a new versioned migration rather than editing an already-applied migration.

## Runtime database profiles

### H2
- In-memory: jdbc:h2:mem:placementdb.
- Hibernate schema mode create-drop.
- Flyway disabled.
- Data resets on application restart.
- Used for local exercises and automated tests.

### MySQL
Activate with SPRING_PROFILES_ACTIVE=mysql.
Set DB_URL, DB_USERNAME and DB_PASSWORD in the environment.
Flyway runs from classpath:db/migration.
Hibernate uses ddl-auto=validate.
Demo vacancy data is disabled.

### Firebase + H2
Activate with SPRING_PROFILES_ACTIVE=firebase and set FIREBASE_PROJECT_ID. This uses the H2 datasource while enabling Firebase JWT validation and role checks.

## Data protection

Real university student information must only be stored in a properly secured deployment with access controls, encrypted transport, controlled backups, retention rules and authorised operator access. Do not commit real registry data or export student records into public examples.
