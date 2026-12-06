# Public demo deployment

This guide deploys the Nexora frontend to Vercel, the Spring Boot API to Render, and PostgreSQL to Neon. The free plans are for a portfolio demo, not a production service: Render's free API sleeps when idle, and Neon free databases have usage limits.

The production Spring profile disables test OTP and the demo admin account. Registration therefore remains unavailable until a real email/SMS OTP provider is integrated. The optional shared student account is public and can modify shared demo data; do not put real personal information in it.

## 1. Prepare an isolated GitHub repository

Create a **private** GitHub repository for Nexora. Run these commands from the Nexora folder, not `C:\Users\satvi`:

```powershell
Set-Location 'C:\Users\satvi\.gemini\antigravity\scratch\nexora'
git init
git add .
git status --short
```

Check that `.env`, `node_modules`, `.next`, and `backend/target` are not staged. Then create the first commit and push it to the new GitHub repository using the repository URL GitHub provides. Never commit cloud passwords or production secrets.

```powershell
git commit -m "Prepare Nexora public demo deployment"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/YOUR-REPOSITORY.git
git push -u origin main
```

Replace the remote URL with the one from your new GitHub repository. If Git asks you to authenticate, complete that flow in your browser; do not paste a GitHub token into chat.

## 2. Create the PostgreSQL database

1. Create a Neon account and a PostgreSQL project.
2. Copy the database host, database name, username, and password from its connection details.
3. Use a JDBC URL for Spring Boot. For example, convert a Neon URL like `postgresql://USER:PASSWORD@HOST/DB?sslmode=require` to `jdbc:postgresql://HOST/DB?sslmode=require`; set username and password separately in Render.
4. Flyway applies the schema migrations when the backend starts. Check Render logs for migration errors before proceeding.

## 3. Deploy the API on Render

1. In Render, create a **Web Service** from the Nexora GitHub repository.
2. Select **Docker** as the runtime and set the root directory to `backend` (the Dockerfile is `backend/Dockerfile`).
3. Choose the Free instance for a demo, or a paid instance if the memory or cold-start limits are unsuitable.
4. Add these environment variables:

| Key | Value |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DATABASE_URL` | `jdbc:postgresql://HOST/DB?sslmode=require` |
| `POSTGRES_USER` | Neon database username |
| `POSTGRES_PASSWORD` | Neon database password |
| `JWT_SECRET` | A new random secret of at least 64 characters |
| `CORS_ALLOWED_ORIGINS` | Your exact Vercel URL, with no trailing slash |
| `SEED_DEMO_DATA` | `true` for the shared student account and sample content |
| `DEMO_PASSWORD` | A new password used only for the public demo account |

Render supplies `PORT`. Do not set `SEED_DEMO_ADMIN`; production explicitly disables admin seeding. To generate random values locally without sharing them, run:

```powershell
node -e "console.log(require('crypto').randomBytes(64).toString('base64'))"
```

Use the generated value for `JWT_SECRET`. Generate a separate value for `DEMO_PASSWORD`; because this password is shown on the public login page, do not reuse it for anything else.

Save and deploy. Note the Render service URL, for example `https://nexora-api.onrender.com`.

## 4. Deploy the frontend on Vercel

1. Import the same GitHub repository into Vercel.
2. Set the project root directory to `frontend` and framework to Next.js.
3. Add these environment variables for the Production environment:

| Key | Value |
|---|---|
| `NEXT_PUBLIC_API_URL` | `https://YOUR-RENDER-SERVICE.onrender.com/api/v1` |
| `NEXT_PUBLIC_DEMO_LOGIN_ENABLED` | `true` |
| `NEXT_PUBLIC_DEMO_EMAIL` | `student@nexora.dev` |
| `NEXT_PUBLIC_DEMO_PASSWORD` | The same value as Render's `DEMO_PASSWORD` |

4. Deploy and note the production Vercel URL.
5. In Render, update `CORS_ALLOWED_ORIGINS` to that exact Vercel origin (for example `https://nexora.vercel.app`) and redeploy the API.

The demo password is intentionally public so resume visitors can sign in. All visitors share the same student account and can affect its demo content. The seeded admin account is disabled in production, and public sign-up is unavailable until OTP delivery is configured.

## 5. Verify the deployment

- Open the Vercel URL and sign in with the shared student credentials shown on the login page.
- Open `https://YOUR-RENDER-SERVICE.onrender.com/v3/api-docs` to confirm the API is reachable.
- Check that feed data survives an API restart; it should, because it is stored in Neon PostgreSQL.
- Try a page after the API has been idle. A delay on the first request is expected on Render's free service while it wakes.
- Do not publish the demo as a production service or use it for real identity documents or personal information.

## AWS note

AWS's current Free Tier advertises up to $200 in credits over six months for new customers; the free account closes after six months unless upgraded. This is temporary trial credit rather than permanent free hosting. Review the [AWS Free Tier terms](https://aws.amazon.com/free/) before choosing AWS.
