# Lead Management

A full-stack lead management application with a React/Vite frontend and a Spring Boot backend.

## Features

- Create, view, edit, re-analyze, and delete leads
- Track lead status: `NEW`, `CONTACTED`, `QUALIFIED`, and `CLOSED`
- Categorize leads as `HOT`, `WARM`, or `COLD` using OpenAI, with a local heuristic fallback
- Send Resend notifications for new leads and acknowledgement emails
- Persist leads locally in H2

## Repository layout

```text
backend/   Spring Boot API and H2 database
frontend/  React and Vite web application
```

## Prerequisites

- Java 25
- Node.js with npm
- An OpenAI API key (optional)
- A Resend API key and verified sender/domain (optional)

The backend Gradle wrapper is included, so a separate Gradle installation is not required.

## Environment variables

| Variable | Required | Default | Purpose |
|---|---|---|---|
| `VITE_API_BASE_URL` | Yes for the frontend | None | Backend base URL, such as `http://localhost:7959` |
| `OPENAI_API_KEY` | No | None | Enables OpenAI lead analysis using `gpt-4o-mini` |
| `RESEND_API_KEY` | No | None | Enables Resend email notifications |
| `RESEND_FROM_EMAIL` | No | `onboarding@resend.dev` | Sender address for Resend emails |
| `RESEND_NOTIFY_TO` | No | `sajiedshahyousuf@gmail.com` | Internal recipient for new-lead notifications |
| `FRONTEND_ORIGIN` | No | `http://localhost:5173` | Allowed CORS origin for the frontend |

Create `frontend/.env.local` for local frontend configuration:

```dotenv
VITE_API_BASE_URL=http://localhost:7959
```

Set backend variables in your shell before starting the backend. For example:

```bash
export OPENAI_API_KEY="your-openai-key"
export RESEND_API_KEY="your-resend-key"
export RESEND_FROM_EMAIL="leads@example.com"
export RESEND_NOTIFY_TO="sales@example.com"
export FRONTEND_ORIGIN="http://localhost:5173"
```

If `OPENAI_API_KEY` is absent or invalid, the backend uses a local heuristic classifier. If `RESEND_API_KEY` or `RESEND_NOTIFY_TO` is absent, email sending is skipped. Email and AI failures do not prevent lead creation.

## Run locally

Open two terminals from the repository root.

### 1. Start the backend

```bash
cd backend
./gradlew bootRun
```

The API runs at `http://localhost:7959`.

On the first run, Gradle downloads dependencies and the application creates `backend/data/leaddb.*` for persistent H2 data.

### 2. Start the frontend

```bash
cd frontend
npm install
npm run dev
```

Vite normally serves the frontend at `http://localhost:5173`. The exact URL is shown in the terminal.

Keep `FRONTEND_ORIGIN` and `VITE_API_BASE_URL` aligned with the URLs you use.

## Alternative: run the backend JAR

```bash
cd backend
./gradlew build
java -jar build/libs/lead.jar
```

## Build for production

Backend:

```bash
cd backend
./gradlew bootJar
```

The JAR is written to `backend/build/libs/lead.jar`.

Frontend:

```bash
cd frontend
npm run build
```


If you deploy the frontend and backend on different origins, set `FRONTEND_ORIGIN` to the deployed frontend origin and `VITE_API_BASE_URL` to the deployed backend URL before building the frontend.

## Tests and lint

```bash
cd backend
./gradlew test

cd ../frontend
npm run lint
npm run build
```

## API overview

- `GET /api/leads` - list leads
- `GET /api/leads/{id}` - get a lead
- `POST /api/leads` - create a lead
- `PUT /api/leads/{id}` - update a lead
- `PATCH /api/leads/{id}/status` - change status
- `POST /api/leads/{id}/reanalyze` - re-run AI or heuristic analysis
- `DELETE /api/leads/{id}` - delete a lead
- `POST /api/public/leads` - unauthenticated lead intake

## Known limitations

- The API security configuration currently permits all requests; there is no authentication or authorization layer.
- H2 uses a file-backed database under `backend/data/leaddb`. It is suitable for local development and simple deployments, not horizontal scaling or production-grade concurrent workloads.
- OpenAI and Resend integrations require network access and valid credentials. Missing or failed integrations fall back gracefully where implemented.
- Resend may reject unverified sender addresses or recipient domains; use a verified sender and recipient configuration for real email delivery.
- `VITE_API_BASE_URL` is baked into the frontend at build time. Restart the Vite dev server after changing `frontend/.env.local`.
- CORS permits one frontend origin configured by `FRONTEND_ORIGIN`; additional origins require a configuration change.
- The H2 console is disabled in `application.properties`.
