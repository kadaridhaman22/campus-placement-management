# CareerFlow API Reference

All endpoints accept and return JSON unless noted otherwise.

## Health

- `GET /api/v1/health` — Returns `{"status":"UP"}`.

## Candidates

- `POST /api/v1/candidates` — Create a candidate (`fullName`, `email`, optional `phone`, `graduationYear`). Email must be unique. Returns `201 Created`.
- `GET /api/v1/candidates` — List all candidates.
- `GET /api/v1/candidates/{candidateId}` — Get a candidate by ID.
- `PUT /api/v1/candidates/{candidateId}` — Update candidate details.

Example request:

```json
{
  "fullName": "Aarav Sharma",
  "email": "aarav@example.com",
  "phone": "9000000000",
  "graduationYear": 2026
}
```

## Career Profiles & Resume

Create a candidate first, then create or update their career profile.

- `PUT /api/v1/career/profiles/{candidateId}` — Save skills, career interests, CGPA (`0–10`), project count, experience months, and certification count.
- `GET /api/v1/career/profiles/{candidateId}` — Get saved profile and resume metadata.
- `POST /api/v1/career/profiles/{candidateId}/resume` — Upload a PDF, DOCX, or DOC file (max 5 MB) using `multipart/form-data` with field `file`.
- `DELETE /api/v1/career/profiles/{candidateId}/resume` — Delete extracted resume text and metadata (`204 No Content`).
- `GET /api/v1/career/profiles/{candidateId}/analysis` — Run keyword and section detection on the uploaded resume.
- `GET /api/v1/career/profiles/{candidateId}/analysis/ai` — Run Gemini resume analysis using `GEMINI_API_KEY` on the backend (falls back to keyword analysis if no key is set).
- `GET /api/v1/career/profiles/{candidateId}/score` — Calculate the 100-point readiness score and breakdown.
- `GET /api/v1/career/recommendations/{candidateId}` — Rank active jobs by skill overlap.

Example profile request:

```json
{
  "skills": "Java, Spring Boot, SQL, Git, REST APIs",
  "careerInterests": "Backend engineering",
  "cgpa": 8.2,
  "projectCount": 3,
  "experienceMonths": 2,
  "certificationCount": 2
}
```

## Jobs & Applications

- `GET /api/v1/jobs` — List jobs (supports `activeOnly=true|false`).
- `GET /api/v1/jobs/{id}` — Get job details.
- `POST /api/v1/jobs` — Create a job posting.
- `PUT /api/v1/jobs/{id}` — Update a job posting.
- `PATCH /api/v1/jobs/{id}/close` — Close a job posting.
- `POST /api/v1/applications` — Apply with `{"candidateId": 1, "jobId": 1}`.
- `GET /api/v1/applications/candidate/{candidateId}` — List applications for a candidate.
- `GET /api/v1/applications/job/{jobId}` — List applications for a job.
- `PATCH /api/v1/applications/{applicationId}/status` — Update application status.

## Status Codes

| Code | Meaning |
|---|---|
| `200` | OK |
| `201` | Resource created |
| `204` | Deleted |
| `400` | Validation error or invalid upload |
| `404` | Resource not found |
| `409` | Duplicate email/application or invalid status transition |
