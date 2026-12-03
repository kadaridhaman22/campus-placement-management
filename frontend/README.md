# SR University Placement Portal — Web App

React + TypeScript frontend for the SR University Placement Portal.

## Requirements

- Node.js 22.12 or newer (Vite 8 requirement).
- npm.
- A Firebase project with Authentication enabled.
- The Spring Boot backend running locally.

## Firebase setup

1. Create a Firebase project and register a Web App in Firebase Console.
2. In Authentication → Sign-in method, enable **Google** and **Phone**.
3. Add localhost to the authorised domains.
4. Copy .env.example to .env.local.
5. Fill in the Firebase Web App API key, auth domain, project ID and app ID.
6. Keep the Firebase service-account JSON and private keys out of this frontend and out of Git.

The browser app uses Firebase Authentication to sign in with Google or SMS phone verification. A signed-in user can link the other provider to the same Firebase user with linkWithPopup or linkWithPhoneNumber; the Firebase UID remains the account key used by the backend.

## Backend setup

For local development with Firebase security and H2, run this from the repository root:

    export SPRING_PROFILES_ACTIVE=firebase
    export FIREBASE_PROJECT_ID='your-firebase-project-id'
    export APP_SECURITY_BOOTSTRAP_PLACEMENT_OFFICER_UIDS='your-first-placement-officer-firebase-uid'
    mvn spring-boot:run

The bootstrap UID is a one-time administrative trust root for the first Placement Officer account. Keep it private and set it only in the runtime environment. After a placement officer is provisioned, their role is read from the database.

For a persistent MySQL setup, use the mysql profile and configure DB_URL, DB_USERNAME, DB_PASSWORD, FIREBASE_PROJECT_ID, and the bootstrap officer UID. Flyway runs the schema migrations automatically.

The default backend profile is an unauthenticated H2 development mode for the original API exercises. Do not expose that profile to the internet or use it with real student data.

## Run the web app

    cd frontend
    npm install
    cp .env.example .env.local
    # Edit .env.local with your Firebase Web App values.
    npm run dev

Open http://localhost:5173.

## Implemented screens

- Google sign-in and phone OTP sign-in.
- Google / phone provider linking for a single Firebase identity.
- Student activation against the approved SRU registry.
- Student dashboard, vacancy search, application submission, application tracker and profile.
- Recruiter dashboard, approved-company job posting, own vacancy list and applicant status workflow.
- Placement Officer dashboard, student registry maintenance, recruiter provisioning and portal user directory.

## Important onboarding rule

Student activation requires a verified email that matches the email stored for that student in the placement-office-approved registry. A phone-only account can first link its Google sign-in to the same Firebase identity; the phone number itself is never used as a substitute for verifying the approved university email.
