# Rail Fault Desk

A full-stack web application for the **Example Line** where station staff report faults on rail assets and engineers triage, assign, and work them through a server-enforced lifecycle.

Built with **React (Vite + Ant Design + TanStack Query + Zustand)**, **Spring Boot (JPA + Flyway)**, and **PostgreSQL**, packaged with **Docker Compose**.

---

## Documentation

- **[Setup & Running Locally (`docs/setup.md`)](docs/setup.md)** — Full-stack Docker Compose quick start, environment setup, running the automated test suite, and manual verification steps.
- **[Architecture, Decisions & Trade-offs (`docs/architecture.md`)](docs/architecture.md)** — Domain assumptions, frontend state management, backend & database design, cut scope (AI Triage), future improvements, and AI usage note.

---

## System Architecture

![System Architecture](./docs/architecture.png)

---

## Sequence Diagrams

### 1. Engineer Changes a Fault's Status (with Transactional History Write)

Every status transition is validated on the server against the lifecycle rules (including requiring a non-blank note when closing directly from `OPEN`). Updating the fault and appending the `fault_history` record run in a single database transaction.

```mermaid
sequenceDiagram
    autonumber
    actor Eng as Engineer (React UI)
    participant Filter as UserContextFilter
    participant Ctrl as FaultController
    participant Svc as FaultService (@Transactional)
    participant DB as PostgreSQL

    Eng->>Filter: PATCH /api/v1/faults/{id}/status<br/>Header: X-User-Id<br/>Body: { status, version, note }
    Filter->>DB: Resolve user by X-User-Id
    DB-->>Filter: User (role = ENGINEER)
    Filter->>Ctrl: Forward request with UserContext
    Ctrl->>Svc: changeStatus(faultId, request, currentUser)

    Svc->>DB: SELECT fault WHERE id = {id}
    DB-->>Svc: Fault (currentStatus, version)

    Svc->>Svc: Verify role == ENGINEER
    Svc->>Svc: Verify request.version == fault.version
    Svc->>Svc: Validate transition in State Machine<br/>(and non-blank note if OPEN -> CLOSED)

    alt Valid Transition
        Svc->>DB: BEGIN TRANSACTION
        Svc->>DB: UPDATE faults SET status = ?, version = version + 1<br/>WHERE id = ? AND version = ?
        Svc->>DB: INSERT INTO fault_history<br/>(fault_id, from_status, to_status, changed_by, note, created_at)
        Svc->>DB: COMMIT
        DB-->>Svc: Success
        Svc-->>Ctrl: Updated Fault + History DTO
        Ctrl-->>Eng: 200 OK (updated fault, version + 1)
        Eng->>Eng: Invalidate TanStack Query cache & refresh UI
    else Invalid Transition / Missing Close Reason
        Svc-->>Ctrl: Throw FaultServiceException
        Ctrl-->>Eng: 400 / 422 ProblemDetail (no DB changes)
        Eng->>Eng: Display inline error message
    end
```

### 2. Two Engineers Edit the Same Fault Concurrently (`409 Conflict` Recovery)

Optimistic locking (`@Version`) prevents silent overwrites without holding database row locks across HTTP think-time. When a stale update is rejected, the UI alerts the second engineer and automatically refreshes the latest state.

```mermaid
sequenceDiagram
    autonumber
    actor EngA as Engineer A (Tab 1)
    actor EngB as Engineer B (Tab 2)
    participant API as Spring Boot API
    participant DB as PostgreSQL

    EngA->>API: GET /api/v1/faults/1
    API-->>EngA: 200 OK (status: OPEN, version: 0)

    EngB->>API: GET /api/v1/faults/1
    API-->>EngB: 200 OK (status: OPEN, version: 0)

    Note over EngA,EngB: Both engineers view the same fault at version 0

    EngA->>API: PATCH /api/v1/faults/1/status<br/>{ status: ASSIGNED, version: 0 }
    API->>DB: UPDATE faults SET status = 'ASSIGNED', version = 1<br/>WHERE id = 1 AND version = 0
    API->>DB: INSERT INTO fault_history (OPEN -> ASSIGNED)
    DB-->>API: 1 row updated (COMMIT)
    API-->>EngA: 200 OK (status: ASSIGNED, version: 1)

    EngB->>API: PATCH /api/v1/faults/1/status<br/>{ status: CLOSED, version: 0, note: "Duplicate" }
    API->>DB: Load fault (current version = 1 != 0)
    Note over API,DB: Version mismatch / OptimisticLockingFailureException<br/>Transaction rolls back — no overwrite, no history row written
    API-->>EngB: 409 Conflict (RFC 7807 ProblemDetail)

    EngB->>EngB: Show conflict warning banner in FaultDetailDrawer
    EngB->>API: Automatic refetch: GET /api/v1/faults/1
    API-->>EngB: 200 OK (status: ASSIGNED, version: 1 + latest history)
    EngB->>EngB: Render latest fault state & timeline
```