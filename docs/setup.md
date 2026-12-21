# Setup & Running Locally

## Prerequisites

- **Docker** and **Docker Compose**
- *(Optional, only if running tests or services outside Docker)* **Java 21+** and **Node.js 20+**

---

## Quick Start (Full Stack via Docker Compose)

1. **Create your local environment file:**

```bash
cp .env.example .env
```

> Default values in `.env.example` work out of the box for local development. No external API keys are required (the optional AI Triage stretch goal was scoped out).

2. **Build and start PostgreSQL, the Spring Boot backend, and the React frontend:**

```bash
docker compose up --build -d
```

3. **Verify services are running:**

```bash
docker compose ps
```

Schema migrations and initial seed data (10 stations, 14 assets, 4 users, and 12 faults) are applied automatically by **Flyway** when the backend starts.

### Service URLs

| Service | URL |
| :--- | :--- |
| **Frontend (Fault Desk UI)** | `http://localhost:5173` |
| **Backend API** | `http://localhost:8080` |
| **PostgreSQL** | `localhost:5432` |

---

## Running Automated Tests

The backend test suite verifies the fault lifecycle state machine, transactional audit history writes, RBAC rules, and optimistic locking (`409 Conflict`) using H2 in PostgreSQL compatibility mode.

```bash
cd backend
./mvnw test
```

*(No running PostgreSQL container is required for the test suite.)*

---

## Quick Manual Verification

1. **Role-Based Access Control (RBAC):**
   - Use the **User Switcher** in the top-right header to toggle between **Reporter** and **Engineer** accounts.
   - **Reporter:** Sees only their own reported faults; engineer actions are hidden in the UI and rejected with `403 Forbidden` by the API.
   - **Engineer:** Sees all faults, can assign engineers, and can transition statuses through the lifecycle.

2. **Concurrent Edit Conflict (`409 Conflict`):**
   - Open the app in **two browser tabs** as an Engineer and select the **same fault** in both.
   - Update the status in **Tab 1** (succeeds and increments `version`).
   - Attempt to update the status in **Tab 2** — the server rejects the stale version with `409 Conflict` (`ProblemDetail`), and the UI displays a conflict warning alongside the refreshed latest state.

---

## Stopping & Resetting

Stop all containers while preserving database data:

```bash
docker compose down
```

Stop all containers and wipe the database volume for a clean Flyway re-seed:

```bash
docker compose down -v
```