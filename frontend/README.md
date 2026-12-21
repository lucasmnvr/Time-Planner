# Time Planner frontend

React, TypeScript, Vite, and Material UI power the Time Planner interface. The app includes registration and login with email codes, a protected daily dashboard for tasks and meals, and a recipe library.

## Local development

1. Install Node.js and npm.
2. Copy `.env.example` to `.env` and set `VITE_API_URL` to the backend's browser-accessible URL, usually `http://localhost:8080`.
3. Run `npm ci` and `npm run dev` from this folder.
4. Open `http://localhost:5173`. Start the backend and PostgreSQL separately; see the [project README](../README.md).

Vite reads `.env` at startup, so restart the dev server after changing it. The API client sends credentials for refresh-token cookies and attaches the access token to requests.

## Build and checks

- `npm run build`: TypeScript check and production bundle in `dist/`.
- `npm run preview`: serve the built bundle locally.
- `npm run lint`: ESLint check.

The Docker image builds the frontend with a public `VITE_API_URL` build argument and serves it with Nginx. Browser routes fall back to `index.html` so direct navigation to `/dashboard` and `/recipes` works. Do not put secrets in `VITE_` variables because Vite includes them in the browser bundle.
