# Product Vision

## Product direction

**CareerFlow** is an enterprise-style campus placement management portfolio application. It demonstrates how a university placement cell can coordinate students, recruiters, job opportunities, applications, and placement outcomes.

CareerFlow is a portfolio simulation, not a production service for handling real student records.

## Primary objective

Deliver a polished, secure, testable full-stack application with clear architecture and realistic workflows that can be demonstrated in a software engineering interview.

## Initial user personas

- **Student:** maintains a placement profile, discovers eligible opportunities, applies, and tracks application progress.
- **Recruiter:** manages company opportunities and reviews candidate applications.
- **Placement administrator:** manages users, placement drives, eligibility policies, and reporting.

## Product principles

1. Build complete user journeys rather than isolated CRUD screens.
2. Enforce authorization and validation on the server, not only in the UI.
3. Keep API contracts documented and predictable.
4. Use automated tests and CI to protect core workflows.
5. Use synthetic seed data only; never commit credentials or real student personal data.
6. Keep setup reproducible with clear local-development instructions.

## Planned capability areas

- Identity, authentication, and role-based access control
- Student profiles and academic/skill information
- Company and recruiter management
- Job postings and eligibility criteria
- Applications and status tracking
- Interview scheduling and notifications
- Placement analytics and administration dashboards
- Responsive web frontend
- Automated tests, CI, and deployment documentation

## Delivery approach

Work is developed on `feature/pro-platform-upgrade` and reviewed before merging into `main`. Each milestone should have a focused commit and verifiable checks.

## Open product decisions

The institution context, student and recruiter profile fields, eligibility rules, and preferred visual direction will be confirmed with the project owner before those assumptions become product requirements.
