# CareerFlow

**CareerFlow** is an AI-assisted student career and placement guidance platform built as a full-stack software engineering portfolio project.

Students create a career profile, upload a PDF or Word resume, review extracted information, receive a transparent profile-readiness score, and discover jobs ranked by skill overlap.

> CareerFlow is an educational portfolio simulation. The current implementation is not a production hiring system and must not be used to make automated hiring decisions.

## Product experience

1. **Build your profile** — add academic performance, skills, projects, experience, certifications and career interests.
2. **Upload your resume** — PDF, DOCX and legacy DOC files up to 5 MB are accepted by the current backend.
3. **Review extracted content** — CareerFlow extracts text and reports detected resume sections. Students remain responsible for checking and correcting their details.
4. **Understand your readiness** — a transparent 100-point rubric shows the contribution of skills, academics, projects, experience, resume completeness and certifications.
5. **Explore matched roles** — active jobs are ranked using detected skill overlap, with matched skills and skills to explore.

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

- Java 17
- Spring Boot 3.5
- Spring Web and Bean Validation
- Spring Data JPA / Hibernate
- Apache Tika for PDF and Word text extraction
- H2 in-memory development database
- Maven
- JUnit 5 and Spring Boot Test
- GitHub Actions CI

## Run locally

Prerequisites: JDK 17 and Maven 3.9+.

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

## CareerFlow API

| Method | Endpoint | Purpose |
|---|---|---|
| PUT | `/api/v1/career/profiles/{candidateId}` | Create/update student career profile |
| GET | `/api/v1/career/profiles/{candidateId}` | Read profile and resume metadata |
| POST | `/api/v1/career/profiles/{candidateId}/resume` | Upload and extract resume text |
| GET | `/api/v1/career/profiles/{candidateId}/analysis` | Detect resume skills and sections |
| GET | `/api/v1/career/profiles/{candidateId}/score` | Calculate readiness score |
| GET | `/api/v1/career/recommendations/{candidateId}` | Get ranked job recommendations |

The existing candidate, job and application endpoints remain available as supporting APIs. See [docs/API.md](docs/API.md) for full request examples and details.

## Repository layout

```text
src/main/java/com/dhaman/campusplacement/
├── application/   # Existing application workflow
├── candidate/     # Student identity/profile basics
├── career/        # Resume extraction, readiness score, job matching
├── common/        # Shared API exceptions
├── health/        # Health endpoint
└── job/           # Job catalogue
```

## Current engineering status

Implemented in the feature branch:
- Career profile persistence and validation.
- PDF, DOCX and DOC text extraction with a 5 MB upload limit.
- Transparent readiness scoring service and score breakdown.
- Deterministic keyword-based job matching with explanations.
- Unit and integration tests for scoring and profile APIs.
- API documentation and GitHub Actions build verification workflow.

Still planned:
- Responsive frontend and student dashboard.
- AI-assisted skill/entity extraction and personalised recommendations.
- Improved job requirement taxonomy and matching evaluation.
- Authentication, privacy controls and secure user-owned data access.
- Persistent production database, migrations and deployment.

## Security and privacy notes

Authentication and ownership checks are not implemented yet. Resume text is stored in the development database after extraction. Do not upload real personal resumes or deploy this API publicly until authentication, access controls, retention/deletion controls, secure storage and production configuration are implemented.

## Documentation

- [Product vision](docs/PRODUCT_VISION.md)
- [Readiness scoring rubric](docs/SCORING_RUBRIC.md)
- [API reference](docs/API.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Database design](docs/DATABASE.md)
- [Roadmap](docs/ROADMAP.md)
