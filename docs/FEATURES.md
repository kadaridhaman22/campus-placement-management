# Feature Requirements

**Status:** Planned requirements. A feature is not considered implemented until its code and tests are present.

## 1. User roles

### Candidate
A candidate can manage their own profile, browse published jobs, apply for eligible jobs, and track or withdraw their own applications.

### Recruiter
A recruiter can manage job listings they own and review applications submitted to those listings.

### Administrator
An administrator role may be added if required by the final scope. Administrative powers must be explicitly defined and protected; they should not be assumed from a normal recruiter account.

## 2. Authentication and account management

- Candidate and recruiter registration.
- Sign-in using verified credentials.
- Secure password hashing.
- Authentication for protected endpoints.
- Role-based authorisation.
- Account identity and role must come from the authenticated server-side principal, not from a client-supplied user ID.
- Secrets and signing keys must be externalised from committed configuration.

**Acceptance checks**
- Invalid credentials are rejected.
- Passwords are never returned by API responses.
- A candidate cannot access recruiter-only operations.
- A user cannot modify another user's account by changing an ID in a request.

## 3. Candidate profile

Planned profile fields:
- Full name
- Email address
- Phone number (optional)
- Location (optional)
- Skills (optional)
- Short biography (optional)
- Resume reference or URL (optional; file upload handling requires a separate security review)

**Acceptance checks**
- Required fields are validated.
- A candidate can view and update only their own profile.
- Email uniqueness is enforced.

## 4. Job listings

Planned job fields:
- Title
- Company or organisation name
- Location
- Description
- Required skills
- Employment type
- Experience level
- Salary range (optional)
- Publication status
- Recruiter owner
- Created and updated timestamps

Planned operations:
- List published jobs.
- View a job by ID.
- Search by keyword and filter by location, employment type, and experience level.
- Paginate and sort results.
- Create, update, publish, close, and delete or archive a job according to lifecycle rules.

**Acceptance checks**
- Only authorised recruiters can manage their own listings.
- Closed or unpublished jobs cannot receive new applications.
- Search and pagination inputs are validated and bounded.

## 5. Applications

An application links one candidate to one job and may include a cover letter.

Planned statuses:
- `APPLIED`
- `UNDER_REVIEW`
- `SHORTLISTED`
- `HIRED`
- `REJECTED`
- `WITHDRAWN`

Planned operations:
- Candidate submits an application.
- Candidate lists their own applications.
- Candidate withdraws an eligible application.
- Recruiter lists applications for a job they own.
- Recruiter updates application status.

**Acceptance checks**
- A candidate cannot apply twice to the same job.
- A candidate cannot view another candidate's application.
- A recruiter cannot view or update applications for jobs they do not own.
- Status changes follow documented transition rules and are timestamped.

## 6. API quality

- Request validation with useful field-level messages.
- Consistent error response format.
- Appropriate HTTP status codes.
- Pagination for potentially large collections.
- No sensitive data in logs or error responses.
- API documentation added once endpoint contracts stabilise.

## 7. Non-functional requirements

- Maintainable layered design.
- Database constraints for important invariants.
- Automated unit and integration tests.
- Configuration separated by environment.
- Secure handling of authentication credentials and secrets.
- Clear setup and API usage documentation.

## 8. Out of scope for the first release

- Real email delivery and OTP verification.
- Payment processing.
- Complex resume parsing or AI ranking.
- Native mobile applications.
- Multi-tenant enterprise administration.

These may be considered later only after the core workflow is stable.
