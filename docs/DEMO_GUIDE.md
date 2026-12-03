# CareerFlow demo guide

This guide walks through the complete local portfolio demo. Use fictional information only.

## 1. Start the complete application

### Option A — Docker Compose (recommended)

Requirements: Docker Desktop or Docker Engine with the Compose plugin.

From the repository root:

```bash
docker compose up --build
```

Open **http://localhost:4173**. The frontend is served by Nginx and API requests are forwarded to the Spring Boot backend.

The first build may take a few minutes. Keep the terminal open while using the application.

### Option B — Run the backend and frontend separately

Requirements: JDK 17, Maven 3.9+, and Node.js 20+.

Terminal 1, from the repository root:

```bash
mvn clean verify
mvn spring-boot:run
```

Terminal 2:

```bash
cd frontend
npm install
npm run dev
```

Open **http://localhost:5173**. The backend health endpoint is **http://localhost:8080/api/v1/health**.

## 2. Create a fictional student profile

On the welcome screen, use example data such as:

| Field | Example |
|---|---|
| Full name | Aarav Mehta |
| Email | aarav.demo@example.com |
| Phone | 9000000000 |
| Graduation year | 2027 |
| CGPA | 8.4 |
| Projects completed | 3 |
| Skills | Java, Python, SQL, Spring Boot, Git, Docker, communication |
| Career interests | Backend development, cloud engineering |

Save the profile. CareerFlow creates the student record and the linked career profile.

You can use any fictional name and email. If you repeat the demo, use a different email address because candidate email addresses must be unique.

## 3. Explore the dashboard

- **Overview:** review the profile readiness score, six scoring dimensions and recommended next steps.
- **My profile:** update academic details, skills, projects, experience and certifications.
- **Resume analysis:** upload a PDF, DOCX or DOC resume (maximum 5 MB), then review extracted word count, detected skills, detected sections and suggestions.
- **Job matches:** compare your profile with the seeded sample roles. Each recommendation shows a match percentage, matched skills and skill gaps.

The readiness score is a transparent profile-completeness guide. The job match is a separate skill-overlap calculation. Neither is a hiring prediction.

## 4. Try the optional Gemini analysis

Without a Gemini key, the AI analysis action deliberately returns the deterministic analysis and explains that Gemini is not configured.

To enable the provider for a local backend run, set the key in the backend process environment before starting Spring Boot:

```bash
export GEMINI_API_KEY=your_key_here
mvn spring-boot:run
```

For Docker Compose:

```bash
export GEMINI_API_KEY=your_key_here
docker compose up --build
```

Never put the key in React, source control, screenshots or chat messages. If Gemini is enabled, extracted resume text is sent to Google for processing. Use only synthetic demo resumes.

## 5. Test resume deletion

In **Resume analysis**, use the delete-resume action. CareerFlow clears the extracted resume content and metadata while retaining the student career profile. This is separate from deleting the entire student account, which is not implemented.

The **Forget this browser** action only disconnects the saved candidate ID from that browser. It does not delete the backend record.

## 6. Stop the demo and manage its data

Stop the running containers with:

```bash
docker compose down
```

The Compose demo stores H2 data in a named Docker volume, so it survives normal container restarts.

To permanently delete that local demo database and start from a clean state:

```bash
docker compose down -v
```

The `-v` option deletes the named data volume. Use it only when you intentionally want to erase the demo data.

## 7. Current boundaries

CareerFlow is an educational portfolio demo, not a production recruitment platform.

- Authentication, secure sessions and student ownership checks are not implemented.
- Do not deploy the API publicly or upload real personal resumes.
- Local development uses in-memory H2; Docker Compose uses file-backed H2. Neither is a production database configuration.
- OCR for scanned/image-only resumes is not implemented.
- Gemini is optional and has not been live-provider tested without a configured API key.
- Job recommendations use transparent skill overlap, not semantic or AI ranking.

## 8. Automated verification

The latest verified GitHub Actions run for the feature branch completed successfully:

- 22 backend tests passed; 0 failures and 0 errors.
- React/Vite production build passed.
- Backend Docker image build passed.
- Frontend Docker image build passed.

See [GitHub Actions](https://github.com/kadaridhaman22/campus-placement-management/actions) and the [CareerFlow feature pull request](https://github.com/kadaridhaman22/campus-placement-management/pull/2).
