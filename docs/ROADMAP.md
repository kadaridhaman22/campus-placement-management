# CareerFlow Development Roadmap

**Project:** CareerFlow — AI-assisted student career and placement guidance  
**Delivery approach:** Milestones are completed only when code, documentation and relevant verification are in place. Dates are not guaranteed.

## Milestone 0 — Product direction and repository foundation
- [x] Rebrand the product as CareerFlow.
- [x] Define a student-centred portfolio scope.
- [x] Define readiness score dimensions and weights.
- [x] Preserve the existing main branch and develop on `feature/pro-platform-upgrade`.

## Milestone 1 — Backend foundation
- [x] Retain Java 17 and Spring Boot REST architecture.
- [x] Retain candidate identity and job catalogue APIs.
- [x] Add career profile persistence and validation.
- [x] Add local development CORS configuration.
- [x] Configure multipart uploads with a 5 MB limit.

## Milestone 2 — Resume analysis and scoring
- [x] Support PDF, DOCX and legacy DOC uploads.
- [x] Extract readable text with Apache Tika.
- [x] Validate extension, detected content type and file size.
- [x] Detect first-pass skills and common resume sections.
- [x] Return improvement suggestions and analysis limitations.
- [x] Implement the transparent 100-point readiness rubric.
- [x] Add tests for file validation and score calculation.
- [ ] Add OCR for scanned/image-only resumes.
- [x] Add an optional Gemini API provider for evidence-grounded resume analysis with deterministic fallback.

## Milestone 3 — Job recommendations
- [x] Seed five synthetic sample job opportunities.
- [x] Detect catalogue skills in job descriptions.
- [x] Compare declared skills and resume evidence against job requirements.
- [x] Return ranked matches, matched skills, skill gaps and explanations.
- [x] Add tests for skill overlap and false-positive boundaries.
- [ ] Improve requirement extraction and semantic matching.
- [ ] Add filters for role family, location, work mode and experience level.
- [ ] Evaluate recommendations against a curated test dataset.

## Milestone 4 — Student web experience
- [x] Create React/Vite frontend scaffold.
- [x] Build student onboarding and profile editing.
- [x] Build responsive dashboard and readiness breakdown.
- [x] Build resume upload and analysis view.
- [x] Build job match cards and next-step suggestions.
- [x] Add mobile responsive layout.
- [ ] Add visual regression/accessibility review.
- [ ] Add loading, empty and error state refinements based on browser testing.

## Milestone 5 — Security and data handling
- [ ] Implement authentication and secure student sessions.
- [ ] Enforce ownership on student profile and resume endpoints.
- [x] Add a student-facing resume deletion endpoint and UI action (retention policy still needs production design).
- [ ] Move to persistent database configuration and Flyway migrations.
- [ ] Add rate limiting, secure file handling and production CORS configuration.
- [ ] Add privacy and deployment documentation.

## Milestone 6 — AI integration and portfolio delivery
- [x] Add an optional Gemini AI analysis provider with a deterministic fallback.
- [x] Add AI-generated, evidence-grounded improvement suggestions.
- [ ] Add a review/edit step for extracted resume fields.
- [x] Add Docker Compose local demo configuration (not production deployment).
- [ ] Add demo walkthrough, architecture diagram and portfolio screenshots.
- [ ] Complete final security, accessibility and regression checks.

## Definition of done

A feature is complete only when:
1. Its behaviour is implemented.
2. Inputs and failure cases are validated.
3. Relevant automated tests pass.
4. API and product documentation are updated.
5. No credentials, secrets or real student data are committed.
6. The README and roadmap accurately describe the implementation.

## Current verification

GitHub Actions runs Maven `clean verify` on Java 17, a Node.js 20 Vite production build, and Docker builds for both application images. The existing successful run covers the career APIs, readiness scoring, recommendation matching, resume analysis and frontend build. The latest changes trigger fresh CI runs; verify the branch checks before treating this milestone as complete. Gemini integration is tested in fallback mode without a live API key; a live provider smoke test still requires a privately configured key.
