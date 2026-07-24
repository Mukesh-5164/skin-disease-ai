# PROJECT_RULES.md — Project Constitution
# Skin Disease AI Project
# Version: 1.0.0 | Status: PERMANENT | Enacted: 2026-07-24
#
# This document is the constitution of the project.
# It is not a coding standard. It is not an API contract.
# It is the supreme governance document that all developers,
# contributors, and AI assistants must obey without exception.
#
# Violation of these rules is a project failure — not a style preference.

---

## Preamble

This project is a Final Year IEEE research project. It must meet the standards
of academic rigour, production software quality, and long-term maintainability.
Every decision made on this project — whether by a human developer or an AI
assistant — must serve the integrity of the architecture, the clarity of the
codebase, and the reproducibility of the research.

These rules exist not to restrict creativity but to protect the project from
entropy, ambiguity, and accidental damage. They are the single source of
engineering governance and must never be silently overridden.

---

## § 1 — Project Philosophy

### 1.1 Consistency Over Cleverness

Consistent, predictable code is more valuable than clever or compact code.
A junior developer reading this codebase six months from now must be able to
understand every decision without asking for help.

> If two approaches produce the same result, always choose the one
> that is easier to read and maintain — never the one that is shorter.

### 1.2 Readability Over Brevity

- Write code that communicates intent clearly.
- Variable names must be full, descriptive words — never abbreviations.
- Method names must describe what they do — never what they return.
- Comments must explain *why*, not *what*.

### 1.3 Maintainability Over Premature Optimisation

- Do not optimise code until a performance problem is measured and proven.
- Do not add caching, indexing, or parallelism unless it is required.
- Premature optimisation increases complexity, introduces bugs, and violates
  the principle of simplicity that this project is built on.

### 1.4 Architecture Is Non-Negotiable

- The architecture defined in `ARCHITECTURE.md` is frozen.
- No layer may be added, removed, or restructured without a formal decision
  recorded in `DECISIONS.md` and approved by the project architect.
- A shortcut that violates the architecture today becomes a technical debt
  crisis tomorrow. There are no acceptable shortcuts.

### 1.5 Documentation Is Code

- An undocumented change is an incomplete change.
- If you changed a table column, you changed `DATABASE_SCHEMA.md`.
- If you changed an API field, you changed `API_CONTRACT.md`.
- If you changed a variable name, you changed `VARIABLE_DICTIONARY.md`.
- Documentation and code must always be in perfect sync.

---

## § 2 — Architecture Rules

### 2.1 The Canonical Data Flow

The following flow is the only permitted data flow in this system:

```
React (Frontend)
    ↓  HTTP REST (JSON)
Spring Boot REST API
    ↓  Service calls
Spring Service Layer
    ↓  JPA / Repository calls
Spring Repository Layer
    ↓  JDBC / Hibernate
Supabase PostgreSQL
```

For AI inference:
```
Spring Service Layer
    ↓  HTTP REST (internal)
FastAPI AI Service
    ↓  Model inference
EfficientNet-B3 → Grad-CAM
    ↓  Supabase Storage (image upload)
```

For recommendations:
```
Spring Service Layer
    ↓  Gemini Java SDK
Google Gemini API
```

### 2.2 Layer Bypass Is Forbidden

| Violation | Example | Status |
|---|---|---|
| Controller accessing repository directly | `userRepository.findById()` in a Controller | ❌ Permanently Forbidden |
| Controller calling another controller | `authController.login()` in another controller | ❌ Permanently Forbidden |
| React calling the database directly | Supabase JS client in React bypassing Spring Boot | ❌ Permanently Forbidden |
| FastAPI accessing the database | FastAPI making JDBC/SQL calls to PostgreSQL | ❌ Permanently Forbidden |
| Service skipping repository | Raw JDBC `PreparedStatement` in a Service | ❌ Permanently Forbidden |

### 2.3 Layer Responsibilities

| Layer | Is Allowed To | Is NOT Allowed To |
|---|---|---|
| **Controller** | Receive HTTP, validate input, call one service, return response | Access repositories, contain business logic, call other controllers |
| **Service** | Orchestrate business logic, call repositories, call FastAPI, call Gemini | Handle HTTP concerns, access DB directly |
| **Repository** | Execute JPA queries against the database | Contain business logic, call external APIs |
| **Entity** | Represent a database row | Contain business logic, reference other entities via `@ManyToOne` |
| **DTO** | Carry data between layers | Contain business logic, reference entities |
| **FastAPI** | Run inference, generate Grad-CAM, upload images | Access PostgreSQL directly |

### 2.4 One Service Per Domain

Each business domain has exactly one service:

| Domain | Service |
|---|---|
| Authentication | `AuthService` |
| User | `UserService` |
| Patient Visit | `PatientVisitService` |
| Image Upload | `ImageUploadService` |
| Prediction | `PredictionService` |
| Recommendation | `RecommendationService` |
| History | `HistoryService` |

No service may be merged with another without a `DECISIONS.md` entry.

---

## § 3 — Database Rules

### 3.1 Schema Is Frozen

The database schema defined in `DATABASE_SCHEMA.md` is the authoritative truth.

- No table may be created without a `DATABASE_SCHEMA.md` entry.
- No column may be added, renamed, or removed without updating `DATABASE_SCHEMA.md`.
- No constraint may be removed without architect approval.
- No index may be dropped without a documented performance analysis.

### 3.2 Column Renaming Protocol

If a column must be renamed (requires architect approval):

```
Step 1  Update DATABASE_SCHEMA.md
Step 2  Update VARIABLE_DICTIONARY.md
Step 3  Update the Java entity @Column annotation
Step 4  Update any affected DTO field names
Step 5  Update any affected API_CONTRACT.md examples
Step 6  Write a migration SQL file
Step 7  Record the decision in DECISIONS.md
Step 8  Git commit with full explanation
```

Renaming a column in the DB without completing all 8 steps is a violation.

### 3.3 UUID Everywhere

- All primary keys are `UUID` type.
- `BIGINT IDENTITY` or `SERIAL` primary keys are permanently forbidden.
- `gen_random_uuid()` is used at the database level.
- `GenerationType.UUID` is used at the Hibernate level.

### 3.4 Naming Convention in PostgreSQL

- All table names: `snake_case`, plural — `users`, `patient_visits`
- All column names: `snake_case` — `user_id`, `confidence_score`
- All index names: `idx_{table}_{column}` — `idx_users_email`
- All FK constraint names: `fk_{table}_{referenced_table}`
- All check constraints: `chk_{table}_{rule}`

### 3.5 No Duplicate Data

- Data must exist in exactly one place.
- Cross-table duplication (denormalisation) is permitted ONLY when documented
  in `DATABASE_SCHEMA.md` with a specific query-performance justification.
- Example of permitted denormalisation: `user_id` on `image_uploads` (justified
  for query performance — see `DATABASE_SCHEMA.md`).

### 3.6 Timestamp Discipline

- `created_at`: set once on insert, never updated. `@Column(updatable = false)`.
- `updated_at`: updated automatically on every change. `@UpdateTimestamp`.
- `uploaded_at`, `predictedAt`, `generatedAt`: set explicitly by the application
  to record the exact moment the business event occurred — not the DB insert time.
- Never use `java.util.Date` or `java.sql.Timestamp`. Use `LocalDateTime`.

---

## § 4 — API Rules

### 4.1 API Contract Is Frozen

The REST API shape defined in `API_CONTRACT.md` is authoritative.

- No endpoint URL may change without updating `API_CONTRACT.md`.
- No request field may be added or removed without updating `API_CONTRACT.md`.
- No response field may be added or removed without updating `API_CONTRACT.md`.
- No HTTP method may change (e.g. POST → PUT) without an ADR in `DECISIONS.md`.

### 4.2 JSON Field Naming

- All JSON keys are `camelCase` — always, in every endpoint, in every direction.
- No `snake_case` JSON keys are ever permitted on the wire.
- No field may be renamed in JSON without updating `VARIABLE_DICTIONARY.md`.

### 4.3 Breaking Change Protocol

A **breaking change** is any change that causes existing React code to fail:
- Removing a JSON field
- Renaming a JSON field
- Changing a field's data type
- Removing an endpoint
- Changing an endpoint's HTTP method

All breaking changes require:
1. An ADR entry in `DECISIONS.md` marked `BREAKING`
2. Update to `API_CONTRACT.md`
3. Update to `VARIABLE_DICTIONARY.md` if field names change
4. Update to the React TypeScript interfaces in `src/types/`
5. Architect approval before implementation

### 4.4 Response Envelope Consistency

Every API response — success or error — must use the `ApiResponse<T>` envelope.
No endpoint may return a raw entity, raw DTO, or raw JSON object directly.

```json
{ "success": true, "message": "...", "data": {...}, "timestamp": "..." }
```

No exceptions.

### 4.5 Version Prefix

All API endpoints must carry the `/api/v1/` prefix.
If a breaking version is required in future, it uses `/api/v2/` — the old
version continues to work until formally deprecated.

---

## § 5 — Variable Naming Rules

### 5.1 The Dictionary Is Law

`VARIABLE_DICTIONARY.md` defines every variable name in the project.
No variable may be used in any layer unless it exists in that dictionary.

### 5.2 One Name Per Concept

Every business concept has exactly one approved name across all layers:

| Concept | The Only Approved Name |
|---|---|
| The person using the system | `userId` / `fullName` / `email` |
| A skin analysis session | `visitId` |
| The uploaded photo | `imageUploadId` / `originalImageUrl` |
| The CNN output | `predictionId` / `diseaseName` / `confidenceScore` |
| The AI severity classification | `severityLevel` |
| The heatmap image | `gradCamImageUrl` |
| The Gemini output | `recommendationText` |

There is no second option. There is no alias. There is no synonym.

### 5.3 Adding a New Variable

If a new business concept requires a new variable:

1. Propose the name following the project's camelCase convention.
2. Check the forbidden aliases list in `VARIABLE_DICTIONARY.md` — if your name
   is on that list, choose a different name immediately.
3. Add the new variable to `VARIABLE_DICTIONARY.md` across all applicable layers.
4. Document the addition in `DECISIONS.md`.
5. Only then generate code using the new variable.

### 5.4 Forbidden Aliases Are Permanently Banned

The aliases listed in `VARIABLE_DICTIONARY.md` § 12 are permanently forbidden.
They may never be used even temporarily, even in test code, even in comments.

---

## § 6 — Documentation Rules

### 6.1 Document First, Code Second

For any new feature:
- Define the database column in `DATABASE_SCHEMA.md` first.
- Define the variable name in `VARIABLE_DICTIONARY.md` first.
- Define the API shape in `API_CONTRACT.md` first.
- Only then generate code.

Code generated before the documentation is approved is invalid and must be
regenerated after documentation is finalised.

### 6.2 Mandatory Documentation Updates

The following changes require updating ALL listed documents:

| Change | Documents to Update |
|---|---|
| New database table | `DATABASE_SCHEMA.md`, `VARIABLE_DICTIONARY.md`, `MODULE_ROADMAP.md` |
| New database column | `DATABASE_SCHEMA.md`, `VARIABLE_DICTIONARY.md` |
| New API endpoint | `API_CONTRACT.md`, `MODULE_ROADMAP.md` |
| New JSON field | `API_CONTRACT.md`, `VARIABLE_DICTIONARY.md` |
| Architecture change | `ARCHITECTURE.md`, `DECISIONS.md` |
| New module | `PROJECT_SPEC.md`, `ARCHITECTURE.md`, `MODULE_ROADMAP.md` |
| New design decision | `DECISIONS.md` |
| Module completion | `MODULE_ROADMAP.md` |

### 6.3 Document Versioning

Each `.agents/` document carries a version header.
When a document is updated, increment the version in its header
and add the date of the change.

```
# Version: 1.0.0 → 1.1.0
# Last Updated: 2026-07-24 → YYYY-MM-DD
```

Minor updates (typos, formatting): increment patch version (`1.0.0 → 1.0.1`)
Content additions: increment minor version (`1.0.0 → 1.1.0`)
Breaking restructuring: increment major version (`1.0.0 → 2.0.0`)

---

## § 7 — Git Rules

### 7.1 Commit Discipline

- Commit after every **completed layer** — not every file, not every day.
- A commit represents a unit of working, tested, self-contained progress.
- Never commit broken code to the main branch.

### 7.2 Commit Message Format

```
{type}({scope}): {short description}

{optional body — why this change was made}
```

| Type | When to Use |
|---|---|
| `feat` | A new feature or module |
| `fix` | A bug fix |
| `docs` | Documentation-only change |
| `refactor` | Code restructuring with no behaviour change |
| `test` | Adding or updating tests |
| `chore` | Build, dependencies, configuration |

**Examples:**
```
feat(entity): add PatientVisit, ImageUpload, Prediction, Recommendation entities

feat(dto): add all request and response DTOs as Java records

feat(security): add JWT filter and Spring Security configuration

docs(agents): add PROJECT_RULES.md as project constitution
```

### 7.3 What Must Never Be Committed

| Item | Reason |
|---|---|
| `node_modules/` | Regenerated via `npm install` |
| `target/` | Java build output |
| `venv/` | Python virtual environment |
| `.env` | Contains secrets |
| `*.key`, `*.pem` | Private keys |
| `application-local.properties` | Contains DB credentials |
| `__pycache__/` | Python bytecode |
| `*.pyc` | Python compiled files |
| Model weight files (`*.pt`, `*.h5`) | Too large for Git; use Git LFS or a release |

Verify `.gitignore` covers all of the above before the first push.

### 7.4 Branch Strategy

| Branch | Purpose |
|---|---|
| `main` | Always deployable, always stable |
| `develop` | Integration branch for completed features |
| `feature/{name}` | One branch per module or feature |

Merging directly to `main` without a completed module is a violation.

---

## § 8 — Security Rules

### 8.1 Passwords

- Passwords are ALWAYS stored as BCrypt hashes. Never plaintext.
- The raw password from a request is used once (to verify or hash) and
  immediately discarded. It is never logged, stored, or returned.
- `password` is never present in any response DTO or API response JSON.

### 8.2 Secrets Management

The following must NEVER appear in source code or committed files:

| Secret | Where It Lives |
|---|---|
| Database password | Environment variable `DB_PASSWORD` |
| Supabase service key | Environment variable `SUPABASE_SERVICE_KEY` |
| JWT signing secret | Environment variable `JWT_SECRET` |
| Gemini API key | Environment variable `GEMINI_API_KEY` |
| Supabase URL | Environment variable `SUPABASE_URL` |

### 8.3 Environment Variable Discipline

- All secrets are injected via environment variables.
- `application-local.properties` contains only local dev overrides
  and is listed in `.gitignore`.
- `application.properties` contains only non-secret defaults.
- `.env.example` documents every required environment variable
  with placeholder values — never real values.

### 8.4 JWT Rules

- The JWT signing secret must be at least 256 bits (32 characters).
- The `accessToken` must expire in 15 minutes.
- The `refreshToken` must expire in 7 days.
- The `refreshToken` must be delivered via HttpOnly cookie — never in
  the JSON response body.
- The `userId` and `email` must be embedded in JWT claims.
- JWT token payload must never include `password` or any sensitive data.

### 8.5 Input Validation

- All incoming request data must be validated with Jakarta Validation
  before entering the service layer.
- Validation must happen at the controller boundary via `@Valid`.
- No raw user input may be passed to SQL queries (use JPA/JPQL only).
- File uploads must be validated for MIME type and size before processing.

---

## § 9 — AI Assistant Rules

### 9.1 Mandatory Pre-Generation Reading

Before generating ANY code, an AI assistant MUST have reviewed the following
documents in this exact order:

```
1.  AGENTS.md
2.  PROJECT_SPEC.md
3.  ARCHITECTURE.md
4.  DATABASE_SCHEMA.md
5.  VARIABLE_DICTIONARY.md
6.  API_CONTRACT.md
7.  CODING_STANDARD.md
8.  PROJECT_RULES.md           ← This document
9.  DECISIONS.md
10. MODULE_ROADMAP.md
11. PROMPT_RULES.md
```

An AI that generates code without reading these documents has violated
the project constitution. The output must be discarded and regenerated.

### 9.2 Documentation Wins Over User Request

If a user request conflicts with any `.agents/` document:

1. Do NOT silently comply with the user request.
2. Quote the relevant rule from the document.
3. Explain the conflict clearly.
4. Ask the user whether to update the documentation first.
5. If the user confirms, update the document, then generate the code.

Documentation is the ground truth. The user request is a proposal.

### 9.3 No Guessing

If an AI assistant is uncertain about a variable name, API field, architecture
decision, or code pattern:

- STOP.
- Report the ambiguity explicitly.
- Ask the user for clarification.
- Do NOT guess. Do NOT use a "reasonable alternative".

Guessing produces code that silently violates the contract.

### 9.4 Report, Don't Resolve

If the AI detects a contradiction between two `.agents/` documents:

- STOP generating code.
- Quote both contradictions with their document sources.
- Ask the user to resolve the conflict.
- Wait for explicit instruction before proceeding.

### 9.5 Progress Tracking Is Mandatory

After generating any file:
- Find the corresponding entry in `MODULE_ROADMAP.md`.
- Update its status to ✅ with the generation date.
- This must happen in the same session, immediately after generation.

---

## § 10 — Development Workflow

### 10.1 The Canonical Feature Development Sequence

Every new feature or module must follow this exact sequence.
No step may be skipped. No step may be reordered.

```
Step 1  ── DESIGN ──────────────────────────────────────────────
            Define the database schema in DATABASE_SCHEMA.md
            Define all variable names in VARIABLE_DICTIONARY.md
            Define all API endpoints in API_CONTRACT.md

Step 2  ── DATABASE ─────────────────────────────────────────────
            Write SQL migration file
            Apply to Supabase

Step 3  ── ENTITY ───────────────────────────────────────────────
            Generate the Java entity class
            Verify all @Column names match DATABASE_SCHEMA.md
            Verify all field names match VARIABLE_DICTIONARY.md

Step 4  ── REPOSITORY ───────────────────────────────────────────
            Generate the JpaRepository interface
            Add required query methods

Step 5  ── DTO ──────────────────────────────────────────────────
            Generate request record(s) with validation
            Generate response record(s)

Step 6  ── EXCEPTION ────────────────────────────────────────────
            Identify possible failure cases
            Create or reuse custom exception classes

Step 7  ── SERVICE ──────────────────────────────────────────────
            Generate the service interface
            Generate the service implementation
            Inject repositories, external clients via constructor

Step 8  ── CONTROLLER ───────────────────────────────────────────
            Generate the controller
            Map to the URL defined in API_CONTRACT.md
            Validate input with @Valid
            Delegate to service only

Step 9  ── TESTING ──────────────────────────────────────────────
            Write unit tests for service layer
            Write integration tests for controller layer
            All tests must pass before Step 10

Step 10 ── GIT COMMIT ──────────────────────────────────────────
            Commit with a meaningful message (see § 7.2)
            Push to the feature branch

Step 11 ── UPDATE DOCS ─────────────────────────────────────────
            Update MODULE_ROADMAP.md — mark module ✅
            Update any other documents affected by this change
```

### 10.2 No Partial Modules

A module that is 80% complete is not a module — it is a liability.
Do not commit a controller without a service. Do not commit a service
without a repository. All layers of a module are committed together.

---

## § 11 — Definition of Done

A module is **Done** when ALL of the following are true.
If any item is false, the module is **Not Done**.

| Criterion | Verification |
|---|---|
| Code compiles without errors | `mvn clean compile` passes / Python imports cleanly |
| All tests pass | `mvn test` passes / pytest passes |
| No warnings | Zero compiler warnings, zero lint warnings |
| No TODO comments | `grep -r "TODO"` returns nothing in this module |
| No hardcoded secrets | `grep -r "password\|apiKey\|secret"` returns no literals |
| No debug/print statements | No `System.out.println` / `print()` left in production code |
| Documentation updated | All affected `.agents/` documents reflect the change |
| API contract verified | Response shape matches `API_CONTRACT.md` exactly |
| Variable names verified | All names match `VARIABLE_DICTIONARY.md` exactly |
| Git committed | Commit exists with a meaningful message |
| Git pushed | Commit is on the remote branch |
| MODULE_ROADMAP.md updated | Module row shows ✅ with date |

A senior developer or AI assistant must be able to verify every criterion above
independently, without asking the author for clarification.

---

## Amendments

This constitution may be amended only by the project architect.

Every amendment must:

1. Be recorded as a new `ADR` entry in `DECISIONS.md`
2. Increment the version of this document
3. Be announced to all contributors before taking effect

Retroactive amendments are not permitted. An amendment applies from its
enactment date forward only.

---

> **This document supersedes all informal agreements, chat messages, and
> verbal decisions made about project structure. When in doubt, this
> document is the answer.**
>
> Version: 1.0.0 | Enacted: 2026-07-24 | Status: PERMANENT
