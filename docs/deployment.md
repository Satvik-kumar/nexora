# Public demo deployment

This guide deploys the Nexora frontend to Vercel, the Spring Boot API to Render, and PostgreSQL to Neon. The free plans are for a portfolio demo, not a production service: Render's free API sleeps when idle, and Neon free databases have usage limits.

The production Spring profile disables test OTP and demo-admin seeding. For this portfolio demo, signup can be enabled with `OTP_BYPASS_ENABLED=true`: users create their profile and are signed in immediately without proving ownership of their email. This is not appropriate for a production community. The optional shared student account is public and can modify shared demo data; do not put real personal information in it.

## 1. Publish the source to GitHub

The local Nexora repository already has a commit and points to `https://github.com/Satvik-kumar/nexora.git`. The first push must succeed before Render or Vercel can import the project. Sign in to GitHub using GitHub Desktop or VS Code, then run this in PowerShell:

```powershell
git -C 'C:\Users\satvi\.gemini\antigravity\scratch\nexora' push -u origin main
```

Confirm the files appear on the GitHub repository page. Never commit a real `.env` file or paste cloud credentials into chat.

## 2. Create the PostgreSQL database

1. Open [Neon Console](https://console.neon.tech/) and sign up or sign in.
2. Click **New project**. Name it `nexora-demo`, choose the Free plan, and select the region closest to the Render region you plan to use. Keep the default PostgreSQL version, database, and role, then create the project.
3. When the project is ready, click **Connect**. Select the production/default branch, the default database (usually `neondb`), and the default role. Leave connection pooling enabled; the pooled host includes `-pooler`.
4. Copy the connection string and keep it private. It looks similar to:

   ```text
   postgresql://ROLE:PASSWORD@ep-example-pooler.REGION.aws.neon.tech/neondb?sslmode=require&channel_binding=require
   ```

5. Split out the values:
   - `POSTGRES_USER`: the value in place of `ROLE`.
   - `POSTGRES_PASSWORD`: the value in place of `PASSWORD`.
   - `DATABASE_URL`: use the pooled hostname and database name, but change the prefix to JDBC format and keep TLS enabled:

   ```text
   jdbc:postgresql://ep-example-pooler.REGION.aws.neon.tech/neondb?sslmode=require
   ```

   Do not include the username or password in `DATABASE_URL`; Nexora supplies them separately. Replace the example host with the exact host from your own Neon connection details. The `channel_binding` option is optional; the JDBC URL above keeps the required TLS setting without it.

6. You do not need to create tables manually. Flyway creates Nexora's schema during the first backend startup. If startup reports a migration error, stop and check the Render logs before continuing.

## 3. Deploy the API on Render

1. Open [Render Dashboard](https://dashboard.render.com/) and sign up or sign in. Connect GitHub when prompted and authorize access to `Satvik-kumar/nexora`.
2. Click **New +** → **Web Service**, choose `Satvik-kumar/nexora`, and click **Connect**.
3. Configure the service:
   - **Name:** `nexora-api` (or another available name).
   - **Branch:** `main`.
   - **Root Directory:** `backend`.
   - **Runtime/Language:** `Docker`.
   - **Dockerfile Path:** `Dockerfile` (paths are relative to the `backend` root directory).
   - **Region:** the same or nearest available region to Neon.
   - **Instance Type:** **Free** for a portfolio demo. Free services sleep after 15 minutes without traffic and can take about a minute to wake. If the service runs out of memory or the delays are unacceptable, select a paid instance.
4. Add the environment variables below in the **Environment Variables** section. Click **Add Environment Variable** for each row.

| Key | Value |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DATABASE_URL` | `jdbc:postgresql://HOST/DB?sslmode=require` |
| `POSTGRES_USER` | Neon database username |
| `POSTGRES_PASSWORD` | Neon database password |
| `JWT_SECRET` | A new random secret of at least 64 characters |
| `CORS_ALLOWED_ORIGINS` | Temporarily `http://localhost:3000`; replace it with your exact Vercel origin after step 4 |
| `SEED_DEMO_DATA` | `true` for the shared student account and sample content |
| `DEMO_PASSWORD` | A new password used only for the public demo account |
| `OTP_BYPASS_ENABLED` | `true` to let new demo users register and sign in without email OTP |

Render supplies `PORT`; leave it unset. Do not enable `OTP_DEV_MODE` or `SEED_DEMO_ADMIN` in production. To generate random values locally without sharing them, run:

```powershell
node -e "console.log(require('crypto').randomBytes(64).toString('base64'))"
```

Use the generated value for `JWT_SECRET`. Generate a separate value for `DEMO_PASSWORD`; because this password is shown on the public login page, do not reuse it for anything else.

5. To provision a private admin account, add all four variables below temporarily in Render. Choose an email and mobile number not already used by another account; the password must be at least 16 characters.

| Key | Value |
|---|---|
| `ADMIN_BOOTSTRAP_NAME` | Admin display name |
| `ADMIN_BOOTSTRAP_EMAIL` | Admin sign-in email |
| `ADMIN_BOOTSTRAP_MOBILE` | Unique mobile number |
| `ADMIN_BOOTSTRAP_PASSWORD` | Strong, unique password (at least 16 characters) |

Click **Create Web Service** (or save changes and redeploy). After the service starts, confirm the admin account was created in the logs, then remove all four `ADMIN_BOOTSTRAP_*` variables and redeploy. The account remains in the database; these private bootstrap values do not create a public admin-registration path. Do not use the public signup form to create admins.

6. Wait for the Docker build and application startup to finish. Open **Logs** and confirm Flyway completes and the app reports that it started successfully.
7. Copy the Render service URL, for example `https://nexora-api.onrender.com`. Visit `https://YOUR-RENDER-SERVICE.onrender.com/v3/api-docs`; a JSON response confirms the API is reachable. Keep this URL for the frontend setup.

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

The demo password is intentionally public so resume visitors can sign in. All visitors share the same student account and can affect its demo content. Admin accounts must be provisioned privately. With `OTP_BYPASS_ENABLED=true`, anyone can register without proving email ownership; disable the bypass and integrate real OTP before using Nexora for real users.

## 5. Verify the deployment

- Open the Vercel URL and sign in with the shared student credentials shown on the login page.
- Open `https://YOUR-RENDER-SERVICE.onrender.com/v3/api-docs` to confirm the API is reachable.
- Check that feed data survives an API restart; it should, because it is stored in Neon PostgreSQL.
- Try a page after the API has been idle. A delay on the first request is expected on Render's free service while it wakes.
- Do not publish the demo as a production service or use it for real identity documents or personal information.

## AWS note

AWS's current Free Tier advertises up to $200 in credits over six months for new customers; the free account closes after six months unless upgraded. This is temporary trial credit rather than permanent free hosting. Review the [AWS Free Tier terms](https://aws.amazon.com/free/) before choosing AWS.
