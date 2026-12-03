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

## Jobs and legacy application workflow

The repository retains its original job catalogue and application workflow as supporting demonstration APIs. The primary CareerFlow student experience uses the career profile and recommendation endpoints below.

### Apply for a job

`POST /api/v1/applications`

Request:

```json
{
  "candidateId": 1,
  "jobId": 1
}
```

Returns `201 Created` with initial status `APPLIED`. A candidate cannot apply to the same job more than once. The job must be active.

### List a candidate's applications

`GET /api/v1/applications/candidate/{candidateId}`

### List applicants for a job

`GET /api/v1/applications/job/{jobId}`

### Update application status

`PATCH /api/v1/applications/{applicationId}/status`

Request:

```json
{"status":"UNDER_REVIEW"}
```

Allowed transitions:

- `APPLIED` → `UNDER_REVIEW`, `REJECTED`, or `WITHDRAWN`
- `UNDER_REVIEW` → `SHORTLISTED` or `REJECTED`
- `SHORTLISTED` → `HIRED` or `REJECTED`
- `HIRED`, `REJECTED`, and `WITHDRAWN` are terminal states.

## CareerFlow student profile and recommendations

The career endpoints use the existing candidate record as the student identity. Create a candidate first, then create or update their career profile.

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

CGPA must be between 0 and 10. Counts must be non-negative and within the request validation limits. The operation is an upsert for the candidate's career profile.

### Get a career profile

`GET /api/v1/career/profiles/{candidateId}`

Returns the student's academic and career information plus resume metadata. Extracted resume text is not returned by this endpoint.

### Upload a resume

`POST /api/v1/career/profiles/{candidateId}/resume`

Content type: `multipart/form-data`  
Form field: `file`

Supported formats: PDF, DOCX and legacy DOC. Maximum upload size: 5 MB. CareerFlow extracts text and stores the extracted text for scoring and matching; it does not currently store the original file bytes. Scanned/image-only PDFs require OCR, which is not implemented in this milestone.

The upload response includes the extracted word count and detected section names. Students should review and correct their profile details; extraction is not guaranteed to be perfect.

### Delete an uploaded resume

`DELETE /api/v1/career/profiles/{candidateId}/resume`

Returns `204 No Content`. Clears the stored resume filename, content type, size, extracted text and upload timestamp while retaining the student's career profile. Repeating the request is safe and also returns `204 No Content`.

### Analyse an uploaded resume

`GET /api/v1/career/profiles/{candidateId}/analysis`

Returns detected skills from a curated skill catalogue, detected resume sections, word count, and improvement suggestions. This is deterministic first-pass extraction from document text, not a generative AI model. The response deliberately omits the raw resume text.

### Run Gemini-assisted resume analysis\n\n`GET /api/v1/career/profiles/{candidateId}/analysis/ai`\n\nUses the configured Gemini model to identify evidence-backed skills, resume sections and actionable suggestions. The backend sends a bounded excerpt of extracted resume text to Google Gemini; the API key is read from the backend-only `GEMINI_API_KEY` environment variable and is never exposed to the browser. The model is instructed to treat resume content as untrusted data and not to invent qualifications.\n\nIf the key is not configured or the provider request/response fails, the endpoint returns the deterministic analysis instead and identifies the fallback in `analysisMethod` and `note`. The response schema is the same as the deterministic analysis endpoint. Review all AI output for accuracy. Do not send real personal resumes unless the user has consented to the third-party processing and the applicable privacy requirements have been addressed.\n\n### Get profile readiness score

`GET /api/v1/career/profiles/{candidateId}/score`

Returns a transparent score out of 100 with this initial rubric:

| Dimension | Weight |
|---|---:|
| Technical and soft skills | 25 |
| Academic performance | 20 |
| Projects | 20 |
| Internship/work experience | 15 |
| Resume quality and completeness | 10 |
| Relevant certifications | 10 |

The score is a portfolio readiness indicator, not a hiring prediction or guarantee of placement. Missing evidence does not mean the student lacks ability; it indicates that the profile is incomplete.

### Get job recommendations

`GET /api/v1/career/recommendations/{candidateId}`

Returns active jobs ranked by overlap between detected job-description skills and the student's profile/resume evidence. Each result includes a match percentage, matched skills, skills to explore, and an explanation. This initial matching engine is deterministic and keyword-based; it is not yet a generative AI model.

## HTTP status codes

| Status | Meaning |
|---|---|
| 200 | Request completed |
| 201 | Resource created |
| 204 | Resume data deleted |
| 400 | Request validation failed |
| 404 | Requested resource does not exist |
| 409 | Duplicate resource or invalid workflow transition |

Validation errors include a `fieldErrors` object identifying invalid request fields.

## Current limitations

- Authentication and role-based permissions are not implemented.
- Candidate and recruiter ownership is not enforced; this is a portfolio simulation only.
- H2 in-memory database is used for development; its data resets when the application stops.
- MySQL and versioned schema migrations are not configured yet.
- Pagination and advanced search are not implemented.
- OCR for scanned resumes is not implemented.
- The original resume analysis and job matching remain deterministic. The optional Gemini endpoint enhances resume analysis only; job ranking remains a transparent deterministic skill-overlap calculation.
- These endpoints are a learning/portfolio implementation, not a production-ready recruitment service.
