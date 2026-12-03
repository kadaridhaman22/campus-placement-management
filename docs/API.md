# CareerFlow API Reference

This document describes the current REST API. Unless stated otherwise, request and response bodies use JSON.

## Health

### Check application health

`GET /api/v1/health`

Returns `{"status":"UP"}` when the application is running.

## Candidate and student identity

### Create a candidate

`POST /api/v1/candidates`

Request:

```json
{
  "fullName": "Aarav Sharma",
  "email": "aarav@example.com",
  "phone": "9000000000",
  "graduationYear": 2026
}
```

Email addresses must be unique. Returns `201 Created`.

### List candidates

`GET /api/v1/candidates`

### Get a candidate

`GET /api/v1/candidates/{candidateId}`

### Update a candidate

`PUT /api/v1/candidates/{candidateId}`

Uses the same request fields as candidate creation. The email must remain unique.

## CareerFlow student profile and recommendations

Create a candidate first, then create or update their career profile.

### Create or update a career profile

`PUT /api/v1/career/profiles/{candidateId}`

Request:

```json
{
  "skills": "Java, Spring Boot, SQL, Git, REST APIs",
  "careerInterests": "Backend engineering and cloud development",
  "cgpa": 8.2,
  "projectCount": 3,
  "experienceMonths": 2,
  "certificationCount": 2
}
```

CGPA must be between 0 and 10. Counts are validated and must be non-negative.

### Get a career profile

`GET /api/v1/career/profiles/{candidateId}`

Returns profile details and resume metadata, not raw extracted resume text.

### Upload a resume

`POST /api/v1/career/profiles/{candidateId}/resume`

Content type: `multipart/form-data`; form field: `file`.

Supported formats: PDF, DOCX and legacy DOC. Maximum size: 5 MB. Apache Tika extracts text, which is stored for analysis and recommendations. The original file bytes are not persisted. Scanned/image-only documents require OCR, which is not implemented.

### Delete resume data

`DELETE /api/v1/career/profiles/{candidateId}/resume`

Returns `204 No Content`. Clears the stored filename, content type, size, extracted text and upload timestamp while retaining the career profile.

### Analyse a resume

`GET /api/v1/career/profiles/{candidateId}/analysis`

Returns deterministic detected skills, common resume sections, word count and improvement suggestions. It does not return raw resume text.

### Run optional Gemini analysis

`GET /api/v1/career/profiles/{candidateId}/analysis/ai`

When configured, the backend sends a bounded excerpt of extracted resume text to Google Gemini. The key is read from the backend-only `GEMINI_API_KEY` environment variable. If no key is configured or the provider fails, the deterministic analyser is returned and the response identifies the fallback. Use synthetic demonstration resumes unless third-party processing has been explicitly approved.

### Get readiness score

`GET /api/v1/career/profiles/{candidateId}/score`

The transparent 100-point rubric is:

| Dimension | Weight |
|---|---:|
| Technical and soft skills | 25 |
| Academic performance | 20 |
| Projects | 20 |
| Internship/work experience | 15 |
| Resume quality and completeness | 10 |
| Relevant certifications | 10 |
| **Total** | **100** |

This is a profile-readiness indicator, not a hiring prediction or guarantee of placement.

### Get job recommendations

`GET /api/v1/career/recommendations/{candidateId}`

Returns active jobs ranked by overlap between job-description skills and the student's profile/resume evidence. Results include match percentage, matched skills, skills to explore and an explanation. Matching is deterministic and keyword-based.

## Supporting job and application APIs

The repository retains a basic job catalogue and application workflow.

- `GET /api/v1/jobs` — list active jobs (supports `activeOnly` query parameter).
- `GET /api/v1/jobs/{id}` — read a job.
- `POST /api/v1/jobs` — create a job.
- `PUT /api/v1/jobs/{id}` — update a job.
- `PATCH /api/v1/jobs/{id}/close` — close a job.
- `POST /api/v1/applications` — apply using `candidateId` and `jobId`.
- `GET /api/v1/applications/candidate/{candidateId}` — list candidate applications.
- `GET /api/v1/applications/job/{jobId}` — list applications for a job.
- `PATCH /api/v1/applications/{applicationId}/status` — move an application through allowed status transitions.

## HTTP status codes

| Status | Meaning |
|---|---|
| 200 | Request completed |
| 201 | Resource created |
| 204 | Resume data deleted |
| 400 | Request validation failed |
| 404 | Requested resource does not exist |
| 409 | Duplicate resource or invalid workflow transition |

## Current limitations

- Authentication, secure sessions and candidate ownership enforcement are not implemented. Candidate IDs are not authentication credentials.
- Do not expose the API publicly or upload real personal resumes until authentication and ownership checks are complete.
- H2 is used for local development; PostgreSQL + Flyway are available through the `prod` profile. The PostgreSQL Compose stack has not yet had a live startup/migration smoke test.
- OCR, semantic job matching, pagination and advanced search are not implemented.
- Gemini enhances resume analysis only. Readiness scoring and job ranking remain deterministic.
