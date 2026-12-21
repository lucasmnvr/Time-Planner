# Time Planner

Time Planner is a web app for tracking days, tasks, and meals. Users register and sign in with email verification codes, then use a dashboard to view daily notes and tasks, and to track weight, steps, and macronutrients. The backend stores data in PostgreSQL and issues JWT access tokens with refresh tokens.

## Project layout

- `frontend/`: React, TypeScript, Vite, and Material UI. See [frontend/README.md](frontend/README.md).
- `backend/`: Spring Boot REST API with Spring Security and JPA. See [backend/README.md](backend/README.md).
- `docker-compose.yml`: PostgreSQL, API, and web app.

## Run with Docker Compose

1. Copy `.env.example` to `.env` in the project root and set the database password, a long random JWT secret, and working mail credentials. Docker Compose reads this file. Keep `.env` private.
2. Start Docker, then run `docker compose up --build` from the project root.
3. Open `http://localhost` for the web app. The API is at `http://localhost:8080`; PostgreSQL is published on port `5433`.

The frontend API URL is embedded during the Docker image build. Set `VITE_API_URL` in the root `.env` before building if the API is exposed at another URL, then rebuild the frontend image. The browser must be able to reach that URL. Set `CORS_ALLOWED_ORIGINS` to the browser-facing frontend origin. For HTTPS deployments, set `COOKIE_SECURE=true`; if the frontend and API are on different sites, also set `COOKIE_SAME_SITE=None`.

## Run locally

Prerequisites: Java 21, Node.js compatible with the installed Vite version, npm, and PostgreSQL. Docker Compose can provide PostgreSQL alone with `docker compose up -d db` after the root `.env` is configured.

1. In `backend/`, copy `.env.example` to `.env` or use the existing private `.env`. Set the database, JWT, mail, CORS, and cookie variables described in the [backend README](backend/README.md). For the Compose database, use `jdbc:postgresql://localhost:5433/<DB_NAME>` and the same database credentials as the root `.env`.
2. From `backend/`, run `./gradlew bootRun` on macOS/Linux or `.\gradlew.bat bootRun` on Windows. The API listens on port `8080`. Spring Boot loads `backend/.env` when started from that directory.
3. In `frontend/`, copy `.env.example` to `.env` or use the existing private `.env`. Set `VITE_API_URL=http://localhost:8080`, then run `npm ci` and `npm run dev`. Open `http://localhost:5173`.

Registration and login send one-time codes by email, so configure valid SMTP credentials to complete those flows. The configured mail service uses Gmail SMTP; a Gmail app password may be needed. The backend updates the database schema automatically with Hibernate `ddl-auto=update`.

## Checks

- Backend: run `./gradlew test` (or `.\gradlew.bat test` on Windows) from `backend/`.
- Frontend: run `npm run build` and `npm run lint` from `frontend/`.

The `.env.example` files contain placeholders and safe sample values. Keep real credentials in the ignored `.env` files.
