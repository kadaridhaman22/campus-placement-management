# CareerFlow

**CareerFlow** is a student-centred career guidance portfolio application. Students create a career profile, upload a PDF or Word resume, review extracted information, receive a transparent profile-readiness score, and discover sample jobs ranked by skill overlap.

> CareerFlow is an educational portfolio simulation. The current implementation is not a production hiring system and must not be used to make automated hiring decisions.

## Product experience

1. **Build your profile** — add academic performance, skills, projects, experience, certifications and career interests.
2. **Upload your resume** — PDF, DOCX and legacy DOC files up to 5 MB are accepted by the backend.
3. **Review extracted content** — CareerFlow extracts text and reports detected resume sections. Students remain responsible for checking and correcting their details.
4. **Understand your readiness** — a transparent 100-point rubric shows the contribution of skills, academics, projects, experience, resume completeness and certifications.
5. **Explore matched roles** — active sample jobs are ranked using detected skill overlap, with matched skills and skills to explore.
6. **Control resume data** — students can delete extracted resume data while retaining their career profile.

## Readiness score

| Dimension | Weight |
|---|---:|
| Technical and soft skills | 25 |
| Academic performance | 20 |
| Projects | 20 |
| Internship/work experience | 15 |
| Resume quality and completeness | 10 |
| Relevant certifications | 10 |
| **Total** | **100** |

The score measures profile evidence and completeness. It is not a prediction of employability or a guarantee of placement. Job-specific match percentages are separate from the readiness score.

## Technology

- Java 17 and Spring Boot 3.5
- Spring Web, Bean Validation and Spring Data JPA
- Apache Tika for PDF and Word text extraction
- H2 development database (in-memory locally; file-backed in Docker Compose)
- Maven, JUnit 5 and Spring Boot Test
- React 18, Vite and lucide-react
- Optional Google Gemini API integration for evidence-grounded resume analysis (backend-only key; deterministic fallback)
- Docker and Docker Compose for a local containerised demo
- GitHub Actions CI

## Run locally

Prerequisites: JDK 17, Maven 3.9+, and Node.js 20+.

```bash
git clone https://github.com/kadaridhaman22/campus-placement-management.git
cd campus-placement-management
mvn clean verify
mvn spring-boot:run
```

Health check:

```bash
curl http://localhost:8080/api/v1/health
```

The current development profile uses an in-memory H2 database. Data is reset when the application stops.

In a second terminal, start the frontend:

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. The frontend calls the backend at `http://localhost:8080` by default. Override it with `VITE_API_BASE_URL` when needed.

### Optional Gemini AI

Create a Gemini API key in Google AI Studio, then set it in the backend process environment (never in React or a committed file):

```bash
export GEMINI_API_KEY=your_key_here
mvn spring-boot:run
```

Optionally set `GEMINI_MODEL` (default: `gemini-3.8-flash`). With no key, the AI analysis endpoint returns the deterministic analyser result and explains that Gemini is not configured. If the provider fails, CareerFlow also falls back safely. When enabled, extracted resume text is sent to Google for analysis; use synthetic demonstration resumes only.

### Docker Compose demo

With Docker Desktop or Docker Engine and Compose installed:

```bash
export GEMINI_API_KEY=your_key_here # optional; omit for deterministic fallback
docker compose up --build
```

Open `http://localhost:4173`. The Compose demo uses a file-backed H2 database volume so data survives container restarts. This is still a portfolio/demo configuration, not a production database or security setup.

## CareerFlow API

| Method | Endpoint | Purpose |
|---|---|---|
| PUT | `/api/v1/career/profiles/{candidateId}` | Create/update student career profile |
| GET | `/api/v1/career/profiles/{candidateId}` | Read profile and resume metadata |
| POST | `/api/v1/career/profiles/{candidateId}/resume` | Upload and extract resume text |
| DELETE | `/api/v1/career/profiles/{candidateId}/resume` | Delete extracted resume data |
| GET | `/api/v1/career/profiles/{candidateId}/analysis` | Deterministic resume analysis |
| GET | `/api/v1/career/profiles/{candidateId}/analysis/ai` | Gemini analysis with deterministic fallback |
| GET | `/api/v1/career/profiles/{candidateId}/score` | Calculate readiness score |
| GET | `/api/v1/career/recommendations/{candidateId}` | Get ranked job recommendations |

See [docs/API.md](docs/API.md) for full request examples and details.

## Repository layout

```text
src/main/java/com/dhaman/campusplacement/
├── application/   # Existing application workflow
├── candidate/     # Student identity/profile basics
├── career/        # Resume extraction, readiness score, job matching
├── common/        # Shared API exceptions
├── health/        # Health endpoint
└── job/           # Job catalogue

frontend/
├── src/App.jsx    # Student onboarding and dashboard
└── src/styles.css # Responsive application styling
```

## Current engineering status

Implemented:
- Student onboarding and responsive React dashboard.
- Career profile persistence and validation.
- PDF, DOCX and DOC text extraction with a 5 MB upload limit.
- Deterministic resume section/skill detection and a separate optional Gemini AI analysis endpoint with deterministic fallback.
- Transparent readiness scoring and score breakdown.
- Keyword-based job matching with matched skills, skill gaps and explanations.
- Resume data deletion endpoint that retains the student career profile.
- Automated backend tests, frontend production build and backend/frontend Docker image builds in GitHub Actions.

Not yet implemented:
- Richer semantic parsing and evaluation against a curated resume dataset.
- OCR for scanned/image-only resumes.
- Authentication, secure sessions and student ownership enforcement.
- PostgreSQL production profile, Flyway migrations and a separate production Compose stack (live startup/migration smoke test still required).
- Browser-based end-to-end and accessibility testing.

## Security and privacy notes

This is a portfolio demo, not a production service. Authentication and ownership checks are not implemented, so candidate IDs are not proof of identity. Do not expose the API publicly or upload real personal resumes until authentication, access controls and a retention policy are implemented. Local development uses H2; a PostgreSQL/Flyway production profile and Compose stack are included but still require a live database startup/migration smoke test. If Gemini is enabled, extracted resume text is transmitted to Google's Gemini API for processing. Use synthetic demonstration resumes and never commit the API key.

## Documentation

- [Product vision](docs/PRODUCT_VISION.md)
- [Readiness scoring rubric](docs/SCORING_RUBRIC.md)
- [API reference](docs/API.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Database notes](docs/DATABASE.md)
- [Development roadmap](docs/ROADMAP.md)
- [Local demo walkthrough](docs/DEMO_GUIDE.md)
- [Fresher interview guide](docs/INTERVIEW_GUIDE.md)
- [Postman collection](postman/Campus-Placement-Management.postman_collection.json)

## PostgreSQL production profile

The default profile remains an H2 development/demo setup. A PostgreSQL-backed profile is available for deployment:

1. Create a PostgreSQL database and a least-privilege application user.
2. Set `DATABASE_URL`, `DATABASE_USERNAME`, and `DATABASE_PASSWORD` in the deployment environment.
3. Start the backend with the Spring profile `prod` (for example, set `SPRING_PROFILES_ACTIVE=prod`).
4. Flyway applies versioned SQL migrations from `src/main/resources/db/migration`; Hibernate uses `ddl-auto=validate` and will fail startup if the schema does not match the entities.

Optional connection-pool setting: `DB_POOL_SIZE` (defaults to 10).

Do not use the demo H2 configuration for a public deployment. Do not commit database credentials. Back up PostgreSQL and test migrations against a staging database before production rollout.
### Run the PostgreSQL deployment stack locally

Set `DATABASE_PASSWORD` in your shell (and optionally `DATABASE_USERNAME`), then run:

```bash
docker compose -f docker-compose.production.yml up --build
```

Open `http://localhost:4173`. The database data is persisted in the `careerflow-postgres-data` Docker volume. This stack supplies PostgreSQL and schema migrations, but it does not replace the still-required authentication/authorization work or a deployment security review.
