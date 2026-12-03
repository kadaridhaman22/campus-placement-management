# CareerFlow

CareerFlow is a full-stack student career and placement tracker built with Java, Spring Boot, and React. Students can create a profile, upload a PDF or Word resume, check their profile readiness score out of 100, and see how their skills match available job openings.

## Features

- **Student profile** — Save academic details (CGPA, graduation year), skills, projects, internship months, certifications, and career interests.
- **Resume parsing** — Upload PDF, DOCX, or DOC files (up to 5 MB). Uses Apache Tika on the backend to extract text and detect skills and resume sections.
- **Readiness score** — Calculates a score out of 100 across six weighted categories with suggestions on what to improve.
- **Job matching** — Compares your profile and resume skills against sample job listings and shows matched skills and missing skills for each role.
- **Optional Gemini analysis** — Can send extracted resume text to Google Gemini if `GEMINI_API_KEY` is set; otherwise falls back to keyword-based analysis.
- **Resume management** — Delete extracted resume text and file metadata at any time while keeping your profile.

## Tech Stack

- **Backend:** Java 17, Spring Boot 3.5, Spring Web, Spring Data JPA, Bean Validation, Apache Tika
- **Database:** H2 (local development and Docker demo), PostgreSQL + Flyway (`prod` profile)
- **Frontend:** React 18, Vite, Lucide icons
- **Testing & CI:** JUnit 5, MockMvc, GitHub Actions, Docker & Docker Compose

## Readiness Score Breakdown

| Category | Max Points |
|---|---:|
| Skills | 25 |
| Academics (CGPA) | 20 |
| Projects | 20 |
| Experience (internships / work) | 15 |
| Resume completeness | 10 |
| Certifications | 10 |
| **Total** | **100** |

## Running Locally

Prerequisites: JDK 17, Maven 3.9+, and Node.js 20+.

### 1. Start the backend

```bash
git clone https://github.com/kadaridhaman22/campus-placement-management.git
cd campus-placement-management
mvn clean verify
mvn spring-boot:run
```

Backend runs on `http://localhost:8080` (health check: `GET /api/v1/health`). By default it uses an in-memory H2 database.

To enable optional Gemini resume suggestions, set `GEMINI_API_KEY` in your terminal before starting the backend:

```bash
export GEMINI_API_KEY=your_key_here
mvn spring-boot:run
```

### 2. Start the frontend

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. Set `VITE_API_BASE_URL` if your backend runs on a different host or port.

### 3. Run with Docker Compose

```bash
docker compose up --build
```

Open `http://localhost:4173`.

For the PostgreSQL + Flyway setup (`prod` profile), set `DATABASE_PASSWORD` (and optionally `DATABASE_USERNAME`) and run:

```bash
docker compose -f docker-compose.production.yml up --build
```

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/v1/health` | Health check |
| `POST` | `/api/v1/candidates` | Create student record |
| `PUT` | `/api/v1/career/profiles/{candidateId}` | Create or update career profile |
| `GET` | `/api/v1/career/profiles/{candidateId}` | Get career profile and resume info |
| `POST` | `/api/v1/career/profiles/{candidateId}/resume` | Upload and parse resume |
| `DELETE` | `/api/v1/career/profiles/{candidateId}/resume` | Delete stored resume data |
| `GET` | `/api/v1/career/profiles/{candidateId}/analysis` | Keyword-based resume analysis |
| `GET` | `/api/v1/career/profiles/{candidateId}/analysis/ai` | Gemini resume analysis (with fallback) |
| `GET` | `/api/v1/career/profiles/{candidateId}/score` | Get readiness score breakdown |
| `GET` | `/api/v1/career/recommendations/{candidateId}` | Get ranked job matches |

More request examples and job/application endpoints are in [docs/API.md](docs/API.md), and the schema notes are in [docs/DATABASE.md](docs/DATABASE.md). A Postman collection is also included under [postman/](postman/Campus-Placement-Management.postman_collection.json).

## Project Structure

```text
src/main/java/com/dhaman/campusplacement/
├── application/   # Job application tracking
├── candidate/     # Student details
├── career/        # Career profile, resume parser, scoring, job matching
├── common/        # Error handling and exceptions
├── config/        # CORS config
├── health/        # Health endpoint
└── job/           # Job listings

frontend/
├── src/App.jsx    # Student dashboard and profile forms
└── src/styles.css # Layout and styling
```

## Notes

- Built as a student project using seeded sample jobs and local H2 storage by default.
- Authentication and user login are not added yet, so candidate IDs are stored in browser `localStorage` for local testing.
