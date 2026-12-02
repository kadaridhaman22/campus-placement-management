# REST API Reference

**Base URL:** `http://localhost:8080`  
**API prefix:** `/api/v1`

The endpoints below are implemented in the current development MVP. There is no authentication or role-based authorisation yet. Do not deploy this API publicly with real candidate data until access control, privacy controls, and production database configuration are implemented.

## Health

### Check application health

`GET /api/v1/health`

Example response:

```json
{"status":"UP"}
```

## Jobs

### Create a job

`POST /api/v1/jobs`

Request:

```json
{
  "title": "Junior Java Developer",
  "company": "Example Technologies",
  "location": "Hyderabad",
  "description": "Entry-level Java backend role.",
  "salaryRange": "3-5 LPA"
}
```

Returns `201 Created` and the created job.

### List jobs

`GET /api/v1/jobs`

By default, only active jobs are returned. Use `?activeOnly=false` to include closed jobs.

### Get a job

`GET /api/v1/jobs/{jobId}`

### Update a job

`PUT /api/v1/jobs/{jobId}`

Uses the same JSON request body as job creation.

### Close a job

`PATCH /api/v1/jobs/{jobId}/close`

Closing a job makes it inactive and prevents new applications. Existing applications remain stored.

## Candidates

### Create a candidate profile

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

## Applications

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

## HTTP status codes

| Status | Meaning |
|---|---|
| 200 | Request completed |
| 201 | Resource created |
| 400 | Request validation failed |
| 404 | Requested resource does not exist |
| 409 | Duplicate resource or invalid workflow transition |

Validation errors include a `fieldErrors` object identifying invalid request fields.

## Current limitations

- Authentication and role-based permissions are not implemented.
- Candidate and recruiter ownership is not enforced.
- H2 in-memory database is used for development; its data resets when the application stops.
- MySQL and versioned schema migrations are not configured yet.
- Pagination, search, CV uploads, and cover letters are not implemented.
- These endpoints are a learning/MVP implementation, not a production-ready recruitment service.
