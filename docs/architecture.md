# Architecture, Design Decisions & Trade-offs

## Domain Assumptions

- **Resolved faults cannot be reassigned:** Once a fault reaches `RESOLVED` (or `CLOSED`), it cannot be re-assigned.
- **Engineer-only assignment:** Only users with the `ENGINEER` role can assign or reassign faults; `REPORTER` accounts can only submit faults and track their own reports.
- **API level contracts and decisions:** Assumed the contracts and enforced rules like page size, description length and other validations and checks.

---

## Frontend Architecture

- **UI Component Library (Ant Design):** Chose Ant Design (`antd`) for tables, drawers, modals, forms, and icons to speed up development and put more effort on state management, validation, and conflict handling rather than UI polishing.
- **Three-Tier State Management:**
  - **Server State (TanStack Query):** Owns all API data (`faults`, `faultDetail`, `users`, `stations`, `assets`). Reference data (`stations`, `assets`, `users`) uses caching so it is fetched less, shared across components, and never manually synced into a client store. Mutations automatically invalidate the relevant fault queries.
  - **Global Client State (Zustand + `persist`):** Holds *only* `currentUser`. It is the sole piece of app-wide client state, persists across page reloads, and is readable outside React inside the `apiFetch` client via `useUserStore.getState()`.
  - **Local UI State (`useState`):** Table filters, pagination, selected drawer ID, and modal open state are colocated in the components that own them (`FaultTable`, `CreateFaultButton`) to prevent unnecessary top-level re-renders.
- **URL Filter Sync:** List filters (`status`, `severity`, `stationId`) are initialized from and synced to the URL via native `URLSearchParams` and `window.history.replaceState`, keeping filtered views shareable without introducing a router library for a single-screen layout.
- **Conflict Recovery UX:** When a mutation receives HTTP `409 Conflict`, `FaultDetailDrawer` displays a clear conflict alert and shows refresh to fetch the latest fault data so engineers never silently overwrite each other's changes.

---

## Backend Architecture

- **Core Stack (Spring Boot + Spring Data JPA + Flyway + PostgreSQL):** for strong transactional semantics, easy schema migrations with (`Flyway`), and strict relational integrity out of the box.
- **Separation of API & Business Rules:** Controllers handle HTTP binding and response serialization, while `FaultService` enforces lifecycle transitions, RBAC checks, and version verification. Service-layer errors throw domain-specific `FaultServiceException`s (rather than leaking HTTP concerns via `ResponseStatusException`), which `GlobalExceptionHandler` (`@RestControllerAdvice`) translates into consistent RFC 7807 `ProblemDetail` responses. A catch-all handler captures unexpected runtime exceptions, logging full stack traces server-side while returning a safe, generic `500` payload to clients.
- **Server-side Lifecycle & Transactional Audit History:** Every status transition is validated against the allowed transition map on the server (including enforcing a non-blank note when closing directly from `OPEN`). Updating the fault status and inserting the corresponding `fault_history` row execute inside a single `@Transactional` boundary so both commit or roll back atomically.
- **Concurrent Edits (Optimistic Locking via `@Version`):** Engineers may leave a fault changes open for several minutes while investigating and pessimistic row locks (`SELECT ... FOR UPDATE`) across HTTP think-time would block concurrent readers/writers. Instead, each `Fault` carries a JPA `@Version` column verified against the client-supplied version on update. Stale writes fail fast with HTTP `409 Conflict` (`ProblemDetail`) without mutating the fault or appending history.
- **Server-Side RBAC (`UserContextFilter`):** A servlet filter resolves the `X-User-Id` header into request context on every `/api/v1/**` call. Reporters are scoped to their own reported faults at the query layer and receive `403 Forbidden` on engineer-only mutations (assignment and status transitions).

---

## Database Schema & Indexing

- **Relational Model & Constraints:**
  - `stations (1) -> assets (N) -> faults (N)` with foreign key constraints enforcing referential integrity.
  - `users` referenced by `faults.reporter_id` (`NOT NULL`) and `faults.assignee_id` (nullable until assigned).
  - `fault_history` linked via `fault_id` FK and `changed_by` FK (`users`), storing `from_status`, `to_status`, `note`, and `created_at`.
  - `NOT NULL` and domain constraints on status, severity, and version fields.
- **Append-Only History:** The application layer exposes strictly insert-only operations on `fault_history` (no update or delete endpoints or repository mutations), preserving an immutable audit trail of every lifecycle event.
- **Indexes Matching Query Patterns:**
  - `faults (created_at DESC)` — supports default newest-first ordering on the fault list.
  - `faults (status, severity, created_at DESC)` — accelerates combined filter + sort queries on the main list screen.
  - `faults (asset_id)` — speeds up joins to `assets` and `stations` when filtering by station.
  - `faults (reporter_id, created_at DESC)` — optimizes Reporter-scoped list queries.
  - `fault_history (fault_id, created_at ASC)` — enables fast chronological timeline retrieval in the fault detail view.
- **`spring.jpa.open-in-view: false`:** Disabled intentionally to avoid hidden lazy-loading queries during JSON serialization and keep transaction boundaries explicit.

---

## What Was Cut (Scope Trade-offs)

- **AI Triage Stretch Goal:** Intentionally skipped to stay within the recommended timebox and ensure the core assignment (state machine, optimistic locking, RBAC, database design, and Docker reproducibility) is solid and thoroughly verified.
- **Low-Priority Test Cases:** Focused automated tests on high-risk backend invariants (state machine transitions, `OPEN -> CLOSED` reason validation, concurrent `409` conflict handling, and RBAC) rather than exhaustive getter/setter unit tests or brittle browser E2E tests (Playwright).
- **Production Auth (JWT/OIDC):** Used the stubbed `X-User-Id` header switcher as permitted by the specification.
- **Multi-Page Routing:** Kept the UI on a single page with a detail drawer and creation modal rather than adding full client-side routing.

---

## Future Improvements (With 2 More Weeks)

### Backend
- **OpenAPI / Swagger Documentation:** Integrate `springdoc-openapi` to auto-generate an OpenAPI 3 specification and interactive Swagger UI directly from controller annotations and DTOs, making endpoint contracts and `ProblemDetail` error schemas self-documenting for frontend engineers and reviewers.
- **Support attachments for fault creation:** Add an option to support attachments with fault.
- **Cursor (Keyset) Pagination:** Currently uses offset-based pagination (`LIMIT/OFFSET`) because it maps naturally to Ant Design's numbered table pages and performs well at current data volumes. At higher scale, deep offsets degrade in PostgreSQL (`O(N)` row scanning/discarding) and can cause duplicate or skipped rows when new faults arrive. Depending on the UI pattern (e.g., infinite scroll or next/prev navigation), we would migrate to keyset pagination using `(created_at, id)` cursors (or UUIDv7 primary keys) for stable `O(1)` index seeks.
- **DB Role-Based Append-Only Enforcement:** Rather than enforcing append-only `fault_history` with database triggers (which complicate legitimate operational tasks such as archival, retention deletions, and backfills), we would enforce immutability via PostgreSQL role privileges—granting the application DB role only `SELECT, INSERT` on `fault_history` while reserving `UPDATE, DELETE` for a separate privileged migration/ops role.
- **Production Auth & Fine-Grained RBAC:** Replace `UserContextFilter` with Spring Security + OIDC/JWT, method-level authorization (`@PreAuthorize`), and access scoping.
- **Asynchronous AI Triage:** Implement LLM-based severity/category classification using a Transactional Outbox + background worker so fault creation remains non-blocking. Include strict prompt-template isolation (to mitigate prompt injection), structured JSON output validation, bounded timeouts and retries with idempotency keys, deterministic hazard-keyword safety overrides (e.g., `"smoke"`, `"sparks"`, `"trapped passenger"`), and separate storage for AI suggestions vs. engineer decisions.
- **Observability & Postgres CI Tests:** Add structured logging, OpenTelemetry tracing, and Testcontainers (real PostgreSQL) in CI alongside the fast H2 test suite.

### Frontend
- **Security Hardening & Input Sanitization:** While React escapes rendered text by default to mitigate basic XSS, we would add explicit DOM purification (e.g., `DOMPurify`) before rendering any future rich-text or formatted fault descriptions/notes, enforce strict Content Security Policy (CSP) headers, and layer client-side input sanitization alongside server-side validation.
- **Debounced Full-Text Search:** Add a debounced search bar to query faults by description or asset, synced to URL parameters.
- **Dedicated Fault Detail Page (`/faults/:id`):** Introduce React Router so individual faults have shareable, bookmarkable URLs instead of opening only inside a drawer.
- **Dedicated Create Fault Page (`/faults/new`):** Move fault reporting to its own page with cascading **Station -> Asset** dropdowns to make asset selection faster on larger networks.
- **Visual Polish & Mobile UX:** Apply a cohesive design system and color palette, plus mobile-first responsiveness for station staff reporting faults on handheld devices.
- **Live Updates & Component Tests:** Add SSE/WebSocket updates (or background polling) for real-time board refreshes, plus Vitest + React Testing Library tests for form validation and `409` conflict recovery.

---

## AI Usage Note

**Tools Used:** GitHub Copilot and Gemini.

**Where AI Helped:**
- Accelerating boilerplate for Ant Design components, TanStack Query hooks, and Spring Boot test scaffolding (JUnit 5 + H2 PostgreSQL mode).
- creating indexes and pros and cons of the each index.
- Structuring documentation and Mermaid architecture/sequence diagrams.

**Where AI Was Wrong & How It Was Caught:**
- **Spec Drift & Over-Engineering:** AI added an unrequested Asset filter dropdown to the Create Fault form, extra search filters, and JPA `Specification` boilerplate that was unnecessary for the fixed filter set. Caught by re-checking each UI screen and query against the core assignment brief and trimming the form back to Station, Severity, and Description.
Also added station dropdown and asset drop down and filtered the assets based on the selected station which was not in the spec.
- **Incorrect State Machine Transitions:** An AI-generated transition map allowed invalid jumps (such as `OPEN -> IN_PROGRESS`) and missed the mandatory reason/note rule when closing a fault directly from `OPEN`. Caught during a manual audit against the specification's lifecycle table and locked down with automated state-machine tests.
- **Overly Rigid DB Enforcement:** AI suggested PostgreSQL triggers to enforce append-only `fault_history`. But in a real world application we also need role based db users to perform multiple responsibilities like migrations, archivals and other things. 