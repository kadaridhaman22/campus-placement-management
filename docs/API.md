# REST API Reference

Base URL: http://localhost:8080  
API prefix: /api/v1

## Authentication

Protected endpoints require:

    Authorization: Bearer <Firebase ID token>

The token must be an ID token issued by the configured Firebase project. The backend validates its signature, issuer, audience, subject and authentication time. The Firebase UID (token subject) is the stable account identifier. Roles are resolved server-side from portal_users; clients cannot choose their own role.

The default H2 development profile permits unauthenticated requests for the original API exercises. Do not expose it publicly. Use the firebase profile for H2 + Firebase/JWT/RBAC testing, or mysql for the persistent database profile.

## Public endpoints

### GET /api/v1/health
Returns application status.

### GET /api/v1/jobs
Lists active vacancies. Use ?activeOnly=false to include closed vacancies (authenticated placement officers should use this for administration).

### GET /api/v1/jobs/{jobId}
Returns a single vacancy.

## Identity and registration

### GET /api/v1/auth/me
Requires a valid Firebase ID token. Returns whether the Firebase UID has an activated portal account and, when registered, the name, email, role and recruiter company.

Example response for a signed-in identity that has not completed portal onboarding:

    {
      "registered": false,
      "displayName": null,
      "email": "student@sru.edu.in",
      "role": null,
      "companyName": null
    }

### POST /api/v1/auth/register/student
Requires authentication. Student role is assigned by the server only after the supplied student number matches an active registry record and the Firebase token contains a verified email that matches the registry's university email.

Request:

    { "studentNumber": "SRU000000" }

Returns 201 with the newly activated portal account. The same Firebase UID cannot claim another student's record, and an already-claimed record cannot be claimed by a different UID.

## Student profile

### GET /api/v1/candidates/me
Requires STUDENT role. Returns only the candidate profile linked to the current Firebase UID.

### PUT /api/v1/candidates/me
Requires STUDENT role. Updates the current student's profile. The verified login email cannot be changed through this endpoint.

Example request:

    {
      "fullName": "Student Name",
      "email": "student@sru.edu.in",
      "phone": "+919000000000",
      "graduationYear": 2026
    }

Legacy candidate ID endpoints are restricted to placement officers in the Firebase profile.

## Jobs and recruiters

### GET /api/v1/jobs/mine
Requires RECRUITER or PLACEMENT_OFFICER. Returns job listings created by the current Firebase UID.

### POST /api/v1/jobs
Requires RECRUITER or PLACEMENT_OFFICER.

Request:

    {
      "title": "Graduate Software Engineer",
      "company": "Company name",
      "location": "Hyderabad",
      "description": "Role responsibilities and skills.",
      "salaryRange": "5-7 LPA"
    }

For recruiters, the company is taken from the approved recruiter account rather than trusting the submitted company field. A placement officer can specify the company.

### PUT /api/v1/jobs/{jobId}
Requires RECRUITER or PLACEMENT_OFFICER. Recruiters can update only their own vacancies and cannot change the approved company name.

### PATCH /api/v1/jobs/{jobId}/close
Requires RECRUITER or PLACEMENT_OFFICER. Recruiters can close only their own vacancies.

### POST /api/v1/admin/recruiters
Requires PLACEMENT_OFFICER. Provisions a recruiter using a Firebase UID that has been verified by the placement office.

Request:

    {
      "firebaseUid": "firebase-user-uid",
      "email": "recruiter@company.example",
      "displayName": "Recruiter Name",
      "companyName": "Approved Company"
    }

## Applications

### POST /api/v1/applications/me
Requires STUDENT role. The candidate is derived from the authenticated Firebase UID; the client supplies only a job ID.

Request:

    { "jobId": 1 }

Returns 201 with initial status APPLIED. A student cannot apply twice to the same job, and closed jobs reject new applications.

### GET /api/v1/applications/me
Requires STUDENT role. Lists the current student's application history only.

### GET /api/v1/applications/job/{jobId}
Requires RECRUITER or PLACEMENT_OFFICER. A recruiter may list applicants only for a vacancy they own.

### PATCH /api/v1/applications/{applicationId}/status
Requires RECRUITER or PLACEMENT_OFFICER. Recruiters may update applicants only for their own vacancies.

Request:

    { "status": "UNDER_REVIEW" }

Allowed transitions:
- APPLIED → UNDER_REVIEW, REJECTED or WITHDRAWN.
- UNDER_REVIEW → SHORTLISTED or REJECTED.
- SHORTLISTED → HIRED or REJECTED.
- HIRED, REJECTED and WITHDRAWN are terminal states.

## Placement officer endpoints

All require PLACEMENT_OFFICER.

### POST /api/v1/admin/student-registry
Adds an approved student record.

Request:

    {
      "studentNumber": "SRU000000",
      "fullName": "Student Name",
      "universityEmail": "student@sru.edu.in",
      "graduationYear": 2026
    }

### GET /api/v1/admin/student-registry
Lists approved student registry entries, including whether each has been claimed by a Firebase UID. Avoid exporting or sharing this data outside authorised placement operations.

### GET /api/v1/admin/users
Lists activated portal accounts.

## Error responses

| Status | Meaning |
|---|---|
| 200 | Request completed |
| 201 | Resource created |
| 400 | Validation failed |
| 401 | Missing or invalid authentication |
| 403 | Authenticated identity lacks the required role or ownership |
| 404 | Resource not found |
| 409 | Duplicate resource or invalid workflow transition |

Validation errors include a fieldErrors object. Error responses should not contain access tokens, secrets or private student data beyond what is necessary to explain the request failure.

## Known limitations

- Firebase Authentication client configuration and deployment domains must be configured by the project owner.
- Student activation requires a verified Firebase email matching a registry record; a phone-only identity must link a verified email provider before claiming an SRU record.
- Recruiter provisioning is manual and placement-office controlled; there is no invitation-email workflow yet.
- MySQL migration scripts have not yet been exercised against a live MySQL server in CI.
- Resume uploads, application withdrawal endpoint, notifications, pagination, search filters and reporting exports are not implemented yet.
