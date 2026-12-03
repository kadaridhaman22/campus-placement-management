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
- H2 in-memory development database
- Maven, JUnit 5 and Spring Boot Test
- React 18, Vite and lucide-react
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

## CareerFlow API

| Method | Endpoint | Purpose |
|---|---|---|
| PUT | `/api/v1/career/profiles/{candidateId}` | Create/update student career profile |
| GET | `/api/v1/career/profiles/{candidateId}` | Read profile and resume metadata |
| POST | `/api/v1/career/profiles/{candidateId}/resume` | Upload and extract resume text |
| DELETE | `/api/v1/career/profiles/{candidateId}/resume` | Delete extracted resume data |
| GET | `/api/v1/career/profiles/{candidateId}/analysis` | Detect resume skills and sections |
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
- Resume section/skill detection and improvement prompts using deterministic rules.
- Transparent readiness scoring and score breakdown.
- Keyword-based job matching with matched skills, skill gaps and explanations.
- Resume data deletion endpoint that retains the student career profile.
- Automated backend tests and frontend production build in GitHub Actions.

Not yet implemented:
- Generative AI provider integration and semantic resume parsing.
- OCR for scanned/image-only resumes.
- Authentication, secure sessions and user ownership enforcement.
- Persistent production database, Flyway migrations and deployment configuration.
- Browser-based end-to-end and accessibility testing.

## Security and privacy notes

This is a portfolio demo, not a production service. Authentication and ownership checks are not implemented, and the development database is in-memory. Resume text is stored after extraction until the student deletes it or the application database is reset. Use synthetic demonstration data only; do not upload real personal resumes or deploy the API publicly until authentication, access controls, retention policy, production storage and deployment configuration are implemented.

## Documentation

- [Product vision](docs/PRODUCT_VISION.md)
- [Readiness scoring rubric](docs/SCORING_RUBRIC.md)
- [API reference](docs/API.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Database notes](docs/DATABASE.md)
- [Development roadmap](docs/ROADMAP.md)
- [Postman collection](postman/Campus-Placement-Management.postman_collection.json)
