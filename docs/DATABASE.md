# Database Design

**Status:** Initial logical model. The physical schema and migrations will be finalised during implementation.

## 1. Main entities

### users

| Column | Proposed type | Notes |
|---|---|---|
| id | BIGINT | Primary key |
| full_name | VARCHAR(120) | Required |
| email | VARCHAR(255) | Required; unique |
| password_hash | VARCHAR(255) | Encoded password only |
| role | VARCHAR(30) | CANDIDATE or RECRUITER |
| created_at | TIMESTAMP | Creation time |
| updated_at | TIMESTAMP | Last update |

Candidate and recruiter profile details may be stored in role-specific profile tables if that keeps the model clearer.

### candidate_profiles

| Column | Proposed type | Notes |
|---|---|---|
| id | BIGINT | Primary key |
| user_id | BIGINT | Unique foreign key to users |
| phone | VARCHAR(30) | Optional |
| location | VARCHAR(120) | Optional |
| bio | TEXT | Optional |
| skills | TEXT | Initial simple representation; may become a separate relation |

### recruiter_profiles

| Column | Proposed type | Notes |
|---|---|---|
| id | BIGINT | Primary key |
| user_id | BIGINT | Unique foreign key to users |
| organisation_name | VARCHAR(180) | Required for recruiter workflow |

### jobs

| Column | Proposed type | Notes |
|---|---|---|
| id | BIGINT | Primary key |
| recruiter_id | BIGINT | Foreign key to users |
| title | VARCHAR(180) | Required |
| company_name | VARCHAR(180) | Required |
| location | VARCHAR(120) | Required |
| description | TEXT | Required |
| required_skills | TEXT | Initial simple representation |
| employment_type | VARCHAR(30) | Controlled values |
| experience_level | VARCHAR(30) | Controlled values |
| salary_min | DECIMAL(12,2) | Optional |
| salary_max | DECIMAL(12,2) | Optional |
| status | VARCHAR(30) | DRAFT, PUBLISHED, CLOSED |
| created_at | TIMESTAMP | Creation time |
| updated_at | TIMESTAMP | Last update |

### applications

| Column | Proposed type | Notes |
|---|---|---|
| id | BIGINT | Primary key |
| job_id | BIGINT | Foreign key to jobs |
| candidate_id | BIGINT | Foreign key to users |
| cover_letter | TEXT | Optional |
| status | VARCHAR(30) | Application lifecycle state |
| applied_at | TIMESTAMP | Submission time |
| updated_at | TIMESTAMP | Last status update |

A unique database constraint on (job_id, candidate_id) should prevent duplicate applications even when concurrent requests occur.

## 2. Relationships

```text
users (1) -------- (0..1) candidate_profiles
users (1) -------- (0..1) recruiter_profiles
users (1) -------- (many) jobs
users (1) -------- (many) applications
jobs  (1) -------- (many) applications
```

- One recruiter can own many jobs.
- One candidate can submit many applications.
- One job can receive many applications.
- Each application belongs to exactly one candidate and one job.

## 3. Integrity rules

- User email must be unique.
- Profile user references must be unique.
- Job recruiter reference must point to a recruiter account.
- Application candidate reference must point to a candidate account.
- A candidate can apply to a given job only once.
- Salary minimum must not exceed salary maximum when both are supplied.
- A job must be published to accept applications.
- Status transitions must be checked by the service layer.

## 4. Indexes to consider

- Unique index on users.email.
- Index on jobs.status and jobs.created_at.
- Index on jobs.location and jobs.employment_type where useful.
- Index on jobs.recruiter_id.
- Index on applications.candidate_id and applications.status.
- Index on applications.job_id.
- Unique composite index on applications(job_id, candidate_id).

The actual indexes will be chosen based on query patterns and database behaviour.

## 5. Schema evolution

Database changes should be versioned with a migration tool (for example, Flyway) rather than relying on automatic schema mutation in production. The selected approach will be added to the build configuration and setup guide during implementation.
