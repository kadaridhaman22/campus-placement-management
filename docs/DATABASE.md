# Database Notes

## Tables

The schema uses four tables managed by JPA (and Flyway `V1__initial_schema.sql` in the `prod` profile):

1. **`candidates`** — `id`, `full_name`, `email` (unique), `phone`, `graduation_year`
2. **`career_profiles`** — `id`, `candidate_id` (unique FK to `candidates`), `skills`, `career_interests`, `cgpa`, `project_count`, `experience_months`, `certification_count`, `resume_file_name`, `resume_content_type`, `resume_size_bytes`, `resume_text` (`TEXT`), `resume_uploaded_at`
3. **`jobs`** — `id`, `title`, `company`, `location`, `description`, `salary_range`, `active`, `created_at`
4. **`job_applications`** — `id`, `candidate_id`, `job_id`, `status`, `applied_at` (unique constraint on `(candidate_id, job_id)`)

## Database Profiles

- **Default (local dev):** In-memory H2 (`jdbc:h2:mem:placementdb`) with `ddl-auto=create-drop`.
- **Docker Compose (`docker-compose.yml`):** File-backed H2 stored in the `careerflow-data` volume.
- **PostgreSQL (`prod` profile / `docker-compose.production.yml`):** PostgreSQL 16 with Flyway migrations (`src/main/resources/db/migration/V1__initial_schema.sql`) and `ddl-auto=validate`.
