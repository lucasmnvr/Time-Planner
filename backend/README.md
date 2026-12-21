# Time Planner backend

Spring Boot REST API for users, day plans, tasks, meals, and recipes. It uses PostgreSQL through Spring Data JPA, Spring Security, JWT access tokens, refresh tokens, and email one-time codes for registration and login.

## Local development

1. Install Java 21 and start PostgreSQL. The root `docker-compose.yml` can start just the database with `docker compose up -d db` from the project root.
2. Copy `.env.example` to `.env` in this folder, or use the existing private `.env`. Set the database, JWT, mail, CORS, and cookie variables shown below. The project already has a private `src/main/resources/application-local.properties`; its matching values were copied to `backend/.env`.
3. From this folder, run `./gradlew bootRun` on macOS/Linux or `.\gradlew.bat bootRun` on Windows. The API listens at `http://localhost:8080`.

Spring Boot imports `./.env` from the current working directory. Start the app from `backend/`, or provide equivalent environment variables when starting it elsewhere. The `.env` file is optional for Docker, where Compose supplies the variables directly.

| Variable | Purpose |
| --- | --- |
| `DB_URL` | PostgreSQL JDBC URL, such as `jdbc:postgresql://localhost:5433/timeplanner` for the Compose database |
| `DB_USERNAME` | PostgreSQL user |
| `DB_PASSWORD` | PostgreSQL password |
| `JWT_SECRET` | Long random key used to sign access tokens |
| `MAIL_USERNAME` | Gmail SMTP sender address |
| `MAIL_PASSWORD` | Gmail SMTP app password |
| `CORS_ALLOWED_ORIGINS` | Comma-separated browser origins allowed to call the API, such as `http://localhost:5173,http://localhost` |
| `COOKIE_SECURE` | Set to `true` when the browser accesses the API over HTTPS; `false` for local HTTP |
| `COOKIE_SAME_SITE` | Refresh cookie SameSite policy; `Lax` for the local setup, or `None` for a cross-site frontend and API over HTTPS |

For a database started with Compose, match the username, password, and database name in the root `.env`. `CORS_ALLOWED_ORIGINS` lists frontend origins (scheme, hostname, and port), not API URLs. The backend expects Gmail SMTP on port 587 and sends email codes during authentication.

## API and checks

Authentication endpoints begin with `/auth`, including `/auth/register`, `/auth/login`, `/auth/verify-register`, `/auth/verify-login`, `/auth/refresh`, and `/auth/logout`. The other endpoints are under `/users` and require authentication. The example configuration allows the frontend origins `http://localhost:5173` and `http://localhost`.

Run `./gradlew test` (or `.\gradlew.bat test` on Windows) from this folder to execute the JUnit tests. Hibernate currently uses `ddl-auto=update` to manage the schema.
