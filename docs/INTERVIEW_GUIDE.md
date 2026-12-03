# CareerFlow — Fresher Interview Guide

This guide is written so the developer can explain the project clearly and honestly.

## 1. Thirty-second introduction

"CareerFlow is a student career-guidance application. A student creates a profile, uploads a resume, sees a transparent readiness score and gets sample job recommendations based on skill overlap. I built the backend with Java and Spring Boot, used JPA for persistence, Apache Tika for resume text extraction, and React with Vite for the frontend. I also added an optional Gemini integration for resume feedback, while keeping the scoring and job matching deterministic so the results are explainable."

## 2. Explain the architecture simply

- **React** displays the pages and collects user input.
- **REST API** is the communication layer between the browser and backend.
- **Controller** receives HTTP requests and validates input.
- **Service** contains the business rules.
- **Repository** reads and writes database records through Spring Data JPA.
- **Entity** represents a database table.
- **DTO** controls what data enters and leaves the API.

A typical profile save is: browser sends JSON → controller validates DTO → service checks/updates profile → repository saves entity → API returns response DTO.

## 3. Why these technologies?

| Technology | Why it is used |
|---|---|
| Java 17 | Strongly typed language and common enterprise backend platform |
| Spring Boot | REST APIs, dependency injection, validation and application configuration |
| Spring Data JPA | Reduces repetitive database access code |
| H2 | Quick local development without installing a database |
| PostgreSQL | Persistent relational database option for deployment |
| Flyway | Version-controls database schema changes |
| Apache Tika | Extracts readable text from PDF and Word documents |
| React | Builds reusable, interactive UI components |
| Vite | Fast frontend development and production bundling |
| Docker Compose | Starts the frontend/backend/database demo stack together |
| GitHub Actions | Automatically builds and tests changes |

## 4. The readiness score versus job match

These are deliberately separate.

- The readiness score is out of 100 and measures the completeness of profile evidence across six weighted categories.
- The job match measures overlap between skills found in a job description and skills found in the student's profile/resume.
- Neither is a hiring prediction. A low score may mean the profile has missing information, not that the student lacks ability.

## 5. Why is the original analyser deterministic if Gemini is included?

"The baseline analyser is predictable and works without an external API key. Gemini is an optional enhancement for more detailed resume suggestions. If the key is missing or the provider fails, the application falls back to the deterministic result. I kept job matching and the readiness score deterministic because I want students to understand why a result was produced."

## 6. What happens when a resume is uploaded?

1. The API checks file size, extension and detected content type.
2. Apache Tika extracts readable text.
3. CareerFlow stores extracted text and metadata, not the original binary file.
4. The analyser detects skills and common sections.
5. The scoring and recommendation services use the extracted evidence.
6. The student can delete the stored resume data.

Scanned/image-only PDFs are not supported yet because OCR is not implemented.

## 7. Why both H2 and PostgreSQL?

"H2 makes local development simple. The production profile uses PostgreSQL, environment-based credentials and Flyway migrations. Hibernate validates the schema rather than changing it automatically. The PostgreSQL Compose setup still needs a real startup and migration smoke test before I call it deployment-ready."

## 8. Honest limitations to mention

- Authentication and student ownership checks are not yet implemented.
- OCR for scanned resumes is not implemented.
- Job matching uses keyword/skill overlap, not semantic AI.
- The PostgreSQL stack is configured but needs live smoke testing.
- Gemini live-provider behaviour requires a privately configured API key.
- Browser end-to-end and accessibility checks remain to be completed.

Do not claim these are finished. A good fresher can explain what is implemented, why a limitation exists and how they would approach the next iteration.

## 9. Questions to practise

**Q: What is REST?**  
A way for systems to communicate over HTTP using resources and methods such as GET, POST, PUT and DELETE.

**Q: What is dependency injection?**  
Spring creates and supplies the objects a class needs, rather than the class constructing every dependency itself.

**Q: What is JPA?**  
A Java persistence standard. In this project, Hibernate implements JPA and maps Java entities to relational tables.

**Q: What is a DTO?**  
A Data Transfer Object. It defines the data accepted or returned by an API without exposing database entities directly.

**Q: What is Flyway?**  
A database migration tool. It runs versioned SQL scripts in order so database schema changes are repeatable.

**Q: Why validate both extension and detected file type?**  
A filename can be misleading. Checking the content type adds another layer of validation, although it does not make arbitrary files completely safe.

**Q: What would you improve next?**  
Add authentication and ownership checks first, then complete PostgreSQL smoke tests, add browser end-to-end tests and accessibility checks. OCR and semantic matching can follow as stretch goals.
