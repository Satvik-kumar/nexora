# NEXORA

**Your next circle. Your next opportunity.**

Nexora is a community network for campus, career, locality, and interest-based groups. This repository contains a Next.js frontend and a Spring Boot modular-monolith API backed by PostgreSQL and Flyway.

## Requirements

- Node.js 20.19+ (or 22.13+) and npm
- Java 17 and Maven 3.9+
- Docker Desktop with the Linux container engine for the PostgreSQL quick start

The backend currently targets Java 17. Redis is not part of the MVP runtime; add it only when a backend feature uses it.

## Run locally

Start PostgreSQL:

```powershell
Set-Location infrastructure
docker compose up -d postgres
```

In another terminal, start the API:

```powershell
Set-Location backend
mvn spring-boot:run
```

The development defaults connect to `jdbc:postgresql://localhost:5432/nexora`. The API is at `http://localhost:8080/api/v1`; Swagger UI is at `http://localhost:8080/swagger-ui/index.html`.

In a third terminal, start the frontend:

```powershell
Set-Location frontend
npm install
npm run dev
```

Open `http://localhost:3000`.

## Demo accounts

Demo data is created on an empty database during backend startup:

- Student: `student@nexora.dev` / `Nexora@123`
- Mentor: `mentor@nexora.dev` / `Nexora@123`
- Admin: `admin@nexora.dev` / `Nexora@123`
- Development OTP: `123456`

These are local development credentials only. The production profile does not seed the admin account. The optional public portfolio demo uses the `DEMO_PASSWORD` and `NEXT_PUBLIC_DEMO_PASSWORD` values described in [docs/deployment.md](./docs/deployment.md).

Development OTP mode is enabled by default and is explicitly labelled in the registration flow. No email or SMS is sent; use the local test code `123456`. For a public demo without an email provider, set `OTP_BYPASS_ENABLED=true` on the backend: registration will create a profile and sign the user in immediately without verifying email ownership. This is demo-only behavior and should not be enabled for a production community.

Production admin access is provisioned privately through the backend-only `ADMIN_BOOTSTRAP_*` environment variables. Public registration cannot create admin accounts.

## Current MVP

Implemented and API-backed:

- Public landing page, registration/login, profile editing, and field-level privacy preferences.
- Lobby discovery and membership; home feed reads and post/comment interactions are scoped to joined lobbies.
- Discussions, replies, accepted answers, helpful counts, and reputation updates.
- Opportunity discovery, referral requests, event discovery/RSVP, and admin analytics.
- Member reporting and admin report review.
- Backend role checks, validation, consistent API responses, Flyway schema, and demo seed data.

## Not production-ready yet

- The public demo can skip email OTP; this does not verify that a registrant owns the email address. Do not use the bypass for a production community.
- Verification document submission/storage and a complete member verification application flow are not implemented. Do not upload real identity documents.
- Persistent messaging, notifications, locality listing workflows, and user-facing opportunity/event creation screens remain incomplete.
- The production PostgreSQL/Flyway startup path must be tested with Docker/PostgreSQL before deployment. Never use the committed development passwords or the default JWT secret in production.
- The production profile disables test OTP and demo admin seeding. For a portfolio demo, follow [docs/deployment.md](./docs/deployment.md); its optional shared student account is public and should only contain demo data.

## Public portfolio demo

See [docs/deployment.md](./docs/deployment.md) for a Vercel + Render + Neon deployment walkthrough. The backend Dockerfile and `prod` Spring profile are included. A free-tier deployment may sleep when idle and is not suitable for real users or sensitive data.

## Validation

```powershell
Set-Location frontend
npm run typecheck
npm run lint
npm run build

Set-Location ..\backend
mvn test
```
