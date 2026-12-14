# NEXORA Implementation Plan

## 1. Frontend Architecture (`frontend/`)
- **Framework**: Next.js (App Router) + TypeScript + Tailwind CSS.
- **State & Validation**: TanStack Query for API state, React Hook Form + Zod for forms, Lucide React for icons.
- **Design System**: Deep Indigo (`#1E1B4B`), Electric Violet (`#6D28D9`), Teal Accent (`#0D9488`), off-white light surfaces (`#F8FAFC`), dark dashboard accents.
- **Routes**:
  - Public: `/`, `/auth/login`, `/auth/register`, `/legal/privacy`, `/legal/terms`, `/legal/guidelines`
  - Onboarding: `/onboarding`
  - App: `/app`, `/app/explore`, `/app/lobbies`, `/app/lobbies/[id]`, `/app/opportunities`, `/app/referrals`, `/app/events`, `/app/locality`, `/app/profile`, `/app/notifications`, `/app/messages`
  - Admin: `/admin`

## 2. Backend Architecture (`backend/`)
- **Framework**: Spring Boot 3.x (Modular Monolith), Java 17, Spring Security (JWT access + refresh tokens), Spring Data JPA, Flyway, OpenAPI/Swagger.
- **Modules**: `auth`, `user`, `lobby`, `post`, `opportunity`, `referral`, `event`, `verification`, `reputation`, `moderation`, `notification`, `admin`, `common`.
- **Database**: PostgreSQL with Flyway migrations (`V1__init.sql`).

## 3. Authentication & Security
- Stateless JWT authentication with role-based access control (`STUDENT`, `PROFESSIONAL`, `MENTOR`, `INSTITUTION`, `EMPLOYER`, `LOCAL_PARTNER`, `ADMIN`).
- Development-mode OTP verification with clearly marked test OTP (`123456`).
- Field-level privacy settings, non-public verification documents, no-broker locality enforcement.

## 4. Current implementation status

The current codebase is an MVP foundation, not a production-complete release.

### Working end-to-end

- Registration/login with development OTP or an explicit demo-only OTP bypass, JWT-protected APIs, and backend admin-role enforcement.
- Profile editing and privacy preferences.
- Lobby discovery and membership-scoped feed reads, post creation, discussions, replies, accepted answers, helpful counts, and reputation updates.
- Opportunity discovery, referral requests, event RSVP, report submission, admin report review, and demo data.

### Remaining before production

- Integrate a real OTP delivery provider before enabling email-verified signup; the current public-demo bypass does not verify email ownership.
- Implement private verification-document storage and member verification submission/review UX.
- Finish notifications, persistent messaging, locality listings, and create-opportunity/create-event screens.
- Add pagination and query-level optimization for larger feeds; add integration tests against PostgreSQL.
- Validate the Flyway migration and deployment configuration using a real PostgreSQL service before release.
