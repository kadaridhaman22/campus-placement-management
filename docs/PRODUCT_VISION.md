# Product Vision

## Product direction

**CareerFlow** is an AI-assisted student career and placement guidance portfolio application. A student enters their academic details, skills, and career information, uploads a resume, and receives an understandable profile assessment plus relevant job and placement recommendations.

CareerFlow is a portfolio simulation. It is designed to demonstrate a polished, realistic product experience; it is not intended to operate a real university placement cell or process real student records.

## Primary objective

Build a professional full-stack application that demonstrates practical AI-assisted resume analysis, student employability insights, and explainable job matching in a software engineering portfolio.

## Primary user journey

1. A student creates or completes a profile with academic details, skills, projects, experience, certifications, and career preferences.
2. The student uploads a resume in PDF or Microsoft Word format (`.docx`; legacy `.doc` support subject to reliable parser support).
3. The system extracts relevant information from the resume and presents the extracted profile for review and correction.
4. CareerFlow calculates a transparent profile/readiness score using the rubric below.
5. CareerFlow compares the student's profile with available sample job and placement opportunities.
6. The student receives ranked recommendations with match scores, matched skills, missing skills, and practical improvement suggestions.

## Initial profile-readiness scoring rubric

The initial score is out of 100 and uses these weighted dimensions:

| Dimension | Weight |
|---|---:|
| Technical and soft skills | 25 |
| Academic performance | 20 |
| Projects | 20 |
| Internship/work experience | 15 |
| Resume quality and completeness | 10 |
| Relevant certifications | 10 |
| **Total** | **100** |

Each dimension must be calculated from documented, reviewable criteria. Missing information should be treated as unknown or incomplete—not silently interpreted as poor ability. The dashboard should show each dimension's contribution and specific ways to improve it.

This is a portfolio readiness indicator, not a hiring prediction, objective measure of a person's worth, or guarantee of placement. Job-specific match scores are calculated separately against each opportunity's stated requirements.

## Product scope

The application is student-centred. It does not require separate recruiter or placement-administrator portals for the initial portfolio version. Job opportunities can be supplied through a curated demonstration dataset or a simple admin-managed dataset later if needed.

## Product principles

1. Make resume analysis and job matching the core product, not generic CRUD screens.
2. Show why a score or recommendation was produced; avoid unexplained AI scores.
3. Let students review and correct extracted resume information.
4. Distinguish deterministic scoring/matching from generative AI suggestions.
5. Validate file type and size, protect uploaded files, and use synthetic demonstration data only.
6. Keep APIs documented, tests automated, and local setup reproducible.

## Planned capability areas

- Student profile and academic information
- PDF and Word resume upload, text extraction, and structured skill/experience parsing
- Transparent employability/readiness scoring
- Job and placement opportunity catalogue
- Resume-to-job matching and ranked recommendations
- Skill-gap analysis and actionable improvement suggestions
- Student dashboard and recommendation history
- Responsive frontend
- Automated tests, CI, and deployment documentation

## Delivery approach

Work is developed on `feature/pro-platform-upgrade` and reviewed before merging into `main`. Each milestone should have a focused commit and verifiable checks.

## Open product decisions

AI provider/approach, job dataset strategy, and preferred visual direction will be confirmed with the project owner before implementation.
