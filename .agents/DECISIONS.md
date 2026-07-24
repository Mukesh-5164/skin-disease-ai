# DECISIONS.md — Architecture Decision Records
# Skin Disease AI Project
# Version: 1.0.0 | Last Updated: 2026-07-24
#
# Every architecture decision must be recorded here.
# Do NOT modify past decisions — mark them SUPERSEDED and add a new entry.
# Format: ADR-{number} — {Title}

---

## ADR-001 — Use UUID for All Primary Keys

| Field | Value |
|---|---|
| **Status** | ✅ Approved |
| **Date** | 2026-07-24 |
| **Decided By** | Project Architect |

**Context:**
We needed to choose between auto-increment integers and UUIDs for primary keys.

**Decision:**
All primary keys across all tables use `UUID` type with `DEFAULT gen_random_uuid()` in PostgreSQL and `@GeneratedValue(strategy = GenerationType.UUID)` in Hibernate.

**Rationale:**
- UUIDs are globally unique — safe for distributed systems and future mobile apps
- No sequential ID leakage (attackers cannot enumerate resources)
- Supabase `gen_random_uuid()` is built-in (pgcrypto)
- Works without a DB round-trip before insert

**Consequences:**
- Slightly larger storage than integers (16 bytes vs 4 bytes)
- Slightly slower index scans (acceptable at project scale)

---

## ADR-002 — camelCase JSON Everywhere; snake_case Only in PostgreSQL

| Field | Value |
|---|---|
| **Status** | ✅ Approved |
| **Date** | 2026-07-24 |
| **Decided By** | Project Architect |

**Context:**
We needed a universal naming convention across Java, React, Python, and JSON.

**Decision:**
- JSON keys in all REST APIs and Gemini payloads: `camelCase`
- PostgreSQL column names: `snake_case`
- Java fields: `camelCase` (mapped to `snake_case` via `@Column(name="snake_case")`)
- Python Pydantic: `snake_case` fields with `Field(alias="camelCase")`

**Rationale:**
- `camelCase` is the JavaScript/JSON standard
- `snake_case` is the PostgreSQL community standard
- Python internally uses `snake_case` but exposes `camelCase` via alias
- No translation layer required at API boundary

**Consequences:**
- Python models require `alias` configuration
- Must use `model_dump(by_alias=True)` in FastAPI responses

---

## ADR-003 — Foreign Keys Stored as Raw UUID, Not Entity References

| Field | Value |
|---|---|
| **Status** | ✅ Approved |
| **Date** | 2026-07-24 |
| **Decided By** | Project Architect |

**Context:**
JPA supports both `@ManyToOne` entity references and raw UUID FK fields.

**Decision:**
All FK fields stored as `private UUID fieldName` (e.g. `private UUID userId`). No `@ManyToOne`, no `@OneToMany`, no `@JoinColumn` to another entity.

**Rationale:**
- Prevents N+1 query problems from accidental eager loading
- Joins performed at service layer only, where they are intentional
- Simpler entity classes — entities are pure DB row representations
- Easier testing (no circular entity graph)

**Consequences:**
- Service layer is responsible for cross-table lookups
- No automatic cascade via JPA relationships (enforced at DB level via `ON DELETE CASCADE`)

---

## ADR-004 — Use Stateless JWT Authentication (No Server Sessions)

| Field | Value |
|---|---|
| **Status** | ✅ Approved |
| **Date** | 2026-07-24 |
| **Decided By** | Project Architect |

**Context:**
We needed an authentication strategy for the REST API + React SPA.

**Decision:**
Stateless JWT authentication:
- `accessToken`: 15-minute lifetime, stored in React memory
- `refreshToken`: 7-day lifetime, stored in HttpOnly cookie
- No server-side session store

**Rationale:**
- Compatible with stateless Spring Boot deployment
- HttpOnly cookie prevents XSS access to refresh token
- Short access token lifetime limits exposure window
- Scales horizontally — any server instance can validate

**Consequences:**
- Token revocation requires a deny-list (future scope)
- React must handle token refresh automatically via Axios interceptor

---

## ADR-005 — Use EfficientNet-B3 as the CNN Backbone

| Field | Value |
|---|---|
| **Status** | ✅ Approved |
| **Date** | 2026-07-24 |
| **Decided By** | Project Architect |

**Context:**
Several CNN architectures were considered: ResNet-50, VGG-16, EfficientNet-B0 to B7.

**Decision:**
EfficientNet-B3 as the backbone for skin disease classification.

**Rationale:**
- Best accuracy/parameter tradeoff in the EfficientNet family for this input resolution
- Suitable for 300×300 RGB dermatoscopic images
- Pretrained weights available from ImageNet
- Proven on ISIC / HAM10000 datasets in published research
- Compatible with `pytorch-grad-cam` for Grad-CAM integration

**Consequences:**
- Input images must be resized to 300×300 during preprocessing
- Inference time ~2–5 seconds on CPU; ~0.5s on GPU

---

## ADR-006 — FastAPI as Separate Microservice for AI Inference

| Field | Value |
|---|---|
| **Status** | ✅ Approved |
| **Date** | 2026-07-24 |
| **Decided By** | Project Architect |

**Context:**
AI inference could be embedded in Spring Boot (via Tribuo/DJL) or isolated as a Python service.

**Decision:**
FastAPI (Python 3.11) as a separate microservice on port 8000.

**Rationale:**
- Python ecosystem dominates for ML (PyTorch, torchvision, grad-cam)
- Separation of concerns — Spring Boot handles business logic; FastAPI handles inference
- Independent scalability — GPU pod can be scaled separately
- Aligns with IEEE microservices architecture requirement

**Consequences:**
- Spring Boot must make HTTP calls to FastAPI
- Additional deployment container required

---

## ADR-007 — Use Google Gemini for Recommendation Generation

| Field | Value |
|---|---|
| **Status** | ✅ Approved |
| **Date** | 2026-07-24 |
| **Decided By** | Project Architect |

**Context:**
Options considered: GPT-4, Gemini, open-source LLMs (LLaMA), rule-based system.

**Decision:**
Google Gemini API (`gemini-2.5-flash` model) called from Spring Boot's `RecommendationServiceImpl`.

**Rationale:**
- Available in India (Google Cloud)
- `gemini-2.5-flash` provides high-quality clinical text at low latency
- Generous free tier suitable for a Final Year project
- Google Gemini Java SDK available for Spring Boot integration

**Consequences:**
- Requires `GEMINI_API_KEY` environment variable
- Response quality depends on prompt engineering
- Internet connectivity required at inference time

---

## ADR-008 — Supabase for PostgreSQL and Storage

| Field | Value |
|---|---|
| **Status** | ✅ Approved |
| **Date** | 2026-07-24 |
| **Decided By** | Project Architect |

**Context:**
We needed a managed database and file storage solution.

**Decision:**
Supabase for both PostgreSQL 15 (via JDBC) and object storage (via REST API).

**Rationale:**
- Managed PostgreSQL — no local DB server setup
- Supabase Storage — S3-compatible, returns public URLs (used as `originalImageUrl` / `gradCamImageUrl`)
- Free tier sufficient for project scale
- Simple SDK for Python (`supabase-py`) and direct JDBC URL for Spring Boot

**Consequences:**
- Internet required for all DB operations in development
- Storage URLs must be public (no signed URLs in current design)

---

## ADR-009 — DTOs as Java Records

| Field | Value |
|---|---|
| **Status** | ✅ Approved |
| **Date** | 2026-07-24 |
| **Decided By** | Project Architect |

**Context:**
We needed a DTO strategy for Spring Boot 3.5.x.

**Decision:**
All DTOs (both request and response) implemented as Java `record` types.

**Rationale:**
- Records are immutable by design — perfect for DTOs
- Compact syntax — no Lombok needed
- Native Java 16+ feature, idiomatic in Spring Boot 3.x
- Jakarta Validation works on record components

**Consequences:**
- Cannot use Lombok on records
- Records cannot be subclassed

---

## How to Add a New Decision

Copy this template and append to the bottom of this file:

```
## ADR-{next number} — {Title}

| Field | Value |
|---|---|
| **Status** | ⬜ Proposed / ✅ Approved / ❌ Rejected / 🔁 Superseded |
| **Date** | YYYY-MM-DD |
| **Decided By** | |

**Context:**

**Decision:**

**Rationale:**

**Consequences:**
```

---

## ADR-010 — Separate Registration and Authentication into Two Distinct Endpoints

| Field | Value |
|---|---|
| **Status** | ✅ Approved |
| **Date** | 2026-07-24 |
| **Decided By** | Project Architect |
| **Supersedes** | Previous behaviour of `POST /api/v1/auth/register` returning JWT tokens |

**Context:**
The original design had `POST /api/v1/auth/register` returning `accessToken`,
`refreshToken`, `tokenType`, and `expiresIn` immediately upon user creation.
This merged two distinct responsibilities into a single endpoint: user creation
and authentication token issuance.

**Decision:**
Registration and authentication are separated into two independent endpoints:

`POST /api/v1/auth/register`
- Sole responsibility: validate, hash password, persist user
- Returns: `RegisterResponse` → `{ userId, fullName, email, message }`
- Does NOT generate or return any JWT token

`POST /api/v1/auth/login`
- Sole responsibility: verify credentials, issue JWT tokens
- Returns: `LoginResponse` → `{ accessToken, refreshToken, tokenType, expiresIn }`

**Rationale:**
- **Single Responsibility Principle (SRP):** Each endpoint has exactly one job
- **Cleaner testing:** Registration tests never need JWT mocking; login tests never need BCrypt setup
- **Industry standard:** The OAuth 2.0 and Spring Security patterns separate registration from token issuance
- **Future-proof:** Easy to add email verification step between register and first login
- **Easier debugging:** A failed registration vs a failed login are clearly distinct failure modes
- **MFA / OTP compatibility:** If OTP is added in future, login flow can add a step without touching register
- **OAuth / Google Login compatibility:** External auth providers only affect the login flow

**Consequences:**
- React frontend must call `/register` then redirect to `/login` page (not auto-login)
- `RegisterResponse` record replaces the old `AuthResponse` return type on the register endpoint
- `LoginResponse` is the canonical response for all token-issuing endpoints (login, refresh)
- `API_CONTRACT.md`, `VARIABLE_DICTIONARY.md`, `MODULE_ROADMAP.md`, `PROJECT_SPEC.md`, and `ARCHITECTURE.md` updated accordingly
- No entity changes required — `User.java` is unaffected

---

## ADR-011 — DTOs Use Lombok Classes Instead of Java Records

| Field | Value |
|---|---|
| **Status** | ✅ Approved |
| **Date** | 2026-07-24 |
| **Decided By** | Project Architect |
| **Supersedes** | ADR-009 — DTOs as Java Records |

**Context:**
ADR-009 mandated Java `record` types for all DTOs. During implementation of the
authentication DTO layer, the architect explicitly required Lombok-annotated classes
for the `RegisterRequest` and `RegisterResponse` DTOs, citing better compatibility
with Builder pattern, mutable defaults, and easier future extension.

**Decision:**
All DTOs across the project use Lombok-annotated classes:
```java
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
```
Java `record` types are no longer used for DTOs.

**Rationale:**
- Lombok Builder integrates cleanly with Spring Boot service layer construction
- Easier to add computed fields or transient state in future
- `@Builder.Default` is available for optional field defaults
- No change required to Jakarta Validation — it works identically on Lombok fields
- Consistent with Entity annotation style already established in the project

**Consequences:**
- ADR-009 is permanently superseded — do NOT use Java records for DTOs
- `CODING_STANDARD.md § 1.4` updated to reflect Lombok class requirement
- `MODULE_ROADMAP.md` checklist item "All DTOs use Java records" is updated
- All future DTO generation must use Lombok classes


