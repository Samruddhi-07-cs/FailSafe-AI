# FailSafe AI

**Predict. Prevent. Protect.**

FailSafe AI is an early-warning system for college admission and scholarship workflows. This repository starts as a two-application modular monolith: an Angular SPA and a Spring Boot REST API backed by a relational database.

## Architecture

- `frontend/`: Angular and TypeScript client. Feature areas will be added for student and officer workflows.
- `backend/`: one Spring Boot deployment, organized by controller, service, repository, entity, DTO, config, security, engine, and exception boundaries.
- The backend owns workflow rules, deterministic risk scoring, dependency graph analysis, recommendations, and simulations. Explanations remain separate from the risk calculation.
- MySQL stores application and workflow metadata. Uploaded files will live in external storage; only secure metadata and references belong in MySQL.
- The `local` Spring profile uses file-backed H2 in `backend/data/` so development accounts survive restarts. The `mysql` profile reads connection settings from environment variables.

## Prerequisites

- Node.js 22 and npm
- Angular CLI 21
- Maven 3.9+
- Java 21 recommended (the current environment has Java 26; the backend targets Java 21 bytecode)
- MySQL 8 for persistent local data

## Run the frontend

```powershell
cd frontend
npm start
```

The Angular development server is available at `http://localhost:4200`.

## Run the backend locally

The default `local` profile starts with file-backed H2 and does not require MySQL credentials. The ignored `backend/data/` folder holds local records between runs:

```powershell
cd backend
mvn spring-boot:run
```

Check `http://localhost:8080/api/health` for the setup health response.

## Run with MySQL

Create a database and a least-privilege application user in your local MySQL instance, then set the environment variables for the backend process. Example PowerShell session:

```powershell
$env:SPRING_PROFILES_ACTIVE = "mysql"
$env:DB_URL = "jdbc:mysql://localhost:3306/failsafe_ai?serverTimezone=UTC"
$env:DB_USERNAME = "failsafe_app"
$env:DB_PASSWORD = "your-local-secret"
$env:JWT_SECRET = "your-base64-encoded-32-byte-secret"
cd backend
mvn spring-boot:run
```

`.env.example` lists the expected variables; Spring Boot does not load `.env` files automatically. Keep real credentials out of source control. For this MVP, Hibernate updates tables from the JPA entities on startup. The database itself must exist before the backend starts.

## Backend API

All endpoints except health, register, and login require a bearer JWT. Registration always creates a `STUDENT`; officer accounts must be provisioned by an administrator. Passwords are BCrypt-hashed. Login returns a signed access token and user profile. Configure `JWT_SECRET` with a Base64-encoded random key of at least 32 bytes; when absent under the local profile, a temporary key is generated at startup and tokens expire when the process restarts. Error responses use a consistent JSON structure.

- `GET /api/health`
- `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/me`
- `POST /api/applications`, `GET /api/applications`, `GET /api/applications/{id}`, `PATCH /api/applications/{id}/status`
- `POST /api/applications/{id}/tasks`, `GET /api/applications/{id}/tasks`
- `PATCH /api/tasks/{id}/status`
- `POST /api/applications/{id}/documents`, `GET /api/applications/{id}/documents`
- `PATCH /api/documents/{id}/verification` (officers only)
- `POST /api/applications/{id}/dependencies`, `GET /api/applications/{id}/dependencies`

Document routes store and return metadata only. The binary must already be in external storage; the storage reference is never returned by the API. Students can access only their own applications. Task dependencies reject self-links, duplicates, cross-application links, and cycles; completing a task is rejected while a prerequisite remains incomplete.

Run the backend tests with `mvn test` from `backend/`. The suite exercises registration, authentication, validation, ownership, documents, task status, dependencies, weighted risk, failure chains, and persisted simulations.

## Synthetic hackathon demo

The default `local` profile starts a clearly labeled synthetic scholarship application so the presentation can begin immediately. Sign in with:

- Email: `demo.student@failsafe.local`
- Password: `FailSafe-Demo-2026!`

The demo application is due in five days and includes completed academic details, a missing income certificate, mismatch bank details, pending institute verification, blocked downstream work, and a synthetic dependency chain. It is not a real applicant record.

The analysis endpoints are:

- `GET /api/applications/{id}/risk`
- `GET /api/applications/{id}/failure-chain`
- `GET /api/applications/{id}/recommendations`
- `POST /api/applications/{id}/simulate`

A simulation request uses `taskDurationDays` and `verificationDelayDays`; it recalculates the deterministic heuristic and stores the original/projected values. These scores are heuristic warnings, not validated probability predictions.
