# CODING_STANDARD.md — Coding Standards & Conventions
# Skin Disease AI Project
# Version: 1.0.0 | Status: FROZEN | Last Updated: 2026-07-24

---

## 1. Java / Spring Boot Standards

### 1.1 Naming

| Element | Convention | Example |
|---|---|---|
| Class | PascalCase | `UserService`, `PredictionResponse` |
| Interface | PascalCase | `AuthService`, `UserRepository` |
| Enum | PascalCase (values UPPER) | `VisitStatus`, `PENDING` |
| Method | camelCase verb-first | `createPatientVisit()`, `findByEmail()` |
| Field | camelCase | `userId`, `confidenceScore` |
| Constant | UPPER_SNAKE_CASE | `MAX_FILE_SIZE_BYTES` |
| Package | lowercase.dot | `com.skinai.service.impl` |

### 1.2 Package Structure

```
com.skinai
├── config/          SecurityConfig, CorsConfig, AppConfig
├── controller/      One controller per domain
├── dto/
│   ├── auth/        RegisterRequest, RegisterResponse, LoginRequest, LoginResponse, TokenRefreshRequest
│   ├── request/     All non-auth request DTOs (PatientVisitCreateRequest, UserUpdateRequest)
│   └── response/    All non-auth response DTOs (UserResponse, PatientVisitResponse, etc.)
├── entity/          JPA entities
│   └── enums/       VisitStatus, SeverityLevel
├── exception/       Custom exceptions + GlobalExceptionHandler
├── mapper/          Entity ↔ DTO mappers
├── repository/      JpaRepository interfaces
├── security/        JwtFilter, JwtUtil, UserDetailsServiceImpl
├── service/         Service interfaces
│   └── impl/        Service implementations
└── util/            StorageUtil, GeminiUtil
```

### 1.3 Entity Rules

- Annotate with `@Entity`, `@Table(name = "snake_case_table")`
- Use Lombok: `@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder`
- UUID PKs: `@Id @GeneratedValue(strategy = GenerationType.UUID)`
- Map every field with `@Column(name = "snake_case_column")`
- Timestamps: `@CreationTimestamp` / `@UpdateTimestamp` from `org.hibernate.annotations`
- FK fields: stored as raw `UUID`, NOT as entity references
- JSONB fields: `@JdbcTypeCode(SqlTypes.JSON)`
- BigDecimal for DECIMAL columns: `private BigDecimal confidenceScore`

### 1.4 DTO Rules

- DTOs are Lombok-annotated **classes** (not Java records) — ADR-011 supersedes ADR-009
- Use Lombok: `@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder` on all DTOs
- Auth DTOs: package `com.skinai.dto.auth` — `RegisterRequest`, `RegisterResponse`, `LoginRequest`, `LoginResponse`
- Request DTOs (non-auth): package `com.skinai.dto.request`
- Response DTOs (non-auth): package `com.skinai.dto.response`
- Request DTOs: annotate fields with Jakarta Validation (`@NotBlank`, `@Email`, `@Size`, `@NotNull`, `@Min`, `@Max`)
- Response DTOs: no validation annotations needed
- Naming: `{Domain}{Action}Request` / `{Domain}Response`
- `@Setter` may be omitted from response DTOs (they are read-only after construction)

```java
// Correct
public record UserRegisterRequest(
    @NotBlank @Size(max = 100) String fullName,
    @NotBlank @Email String email,
    @NotBlank @Size(min = 8) String password,
    @NotNull @Min(1) @Max(120) Integer age,
    @NotBlank @Size(max = 20) String gender
) {}

// Correct
public record UserResponse(
    UUID userId,
    String fullName,
    String email,
    Integer age,
    String gender,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
```

### 1.5 Repository Rules

- Extend `JpaRepository<Entity, UUID>`
- No `@Repository` annotation needed (Spring detects it)
- Method name pattern:
  - `findBy{Field}` → single result: `Optional<Entity>`
  - `findAllBy{Field}` → list: `List<Entity>`
  - `existsBy{Field}` → `boolean`
  - `deleteBy{Field}` → `void`

```java
// Correct
Optional<User> findByEmail(String email);
List<PatientVisit> findAllByUserIdOrderByCreatedAtDesc(UUID userId);
boolean existsByEmail(String email);
```

### 1.6 Service Rules

- Define an interface in `com.skinai.service`
- Implement in `com.skinai.service.impl`
- Annotate impl with `@Service`
- Inject repositories via constructor injection (not `@Autowired` field injection)
- All public methods declared in the interface
- Throw custom exceptions (not raw RuntimeException)

### 1.7 Controller Rules

- Annotate with `@RestController @RequestMapping("/api/v1/{resource}")`
- Use `@RequiredArgsConstructor` (Lombok) for constructor injection
- Return `ResponseEntity<ApiResponse<T>>`
- Validate inputs with `@Valid` on `@RequestBody`
- Extract userId from JWT via `@AuthenticationPrincipal` or security context
- No business logic in controllers — delegate to service

### 1.8 Exception Rules

- Custom exception class per scenario: `ResourceNotFoundException`, `DuplicateEmailException`, `UnauthorizedException`, `FileSizeLimitExceededException`
- Global handler: `@RestControllerAdvice GlobalExceptionHandler`
- All handlers return `ApiResponse<Void>` with `success: false`

### 1.9 Lombok Rules

- Always use `@RequiredArgsConstructor` on services and controllers
- Always use `@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder` on entities
- Never use `@Data` on entities (causes `equals`/`hashCode` issues with JPA)

### 1.10 Validation Rules

| Annotation | Used On | Rule |
|---|---|---|
| `@NotBlank` | String fields | Must not be null or whitespace |
| `@NotNull` | Non-string fields | Must not be null |
| `@Email` | email field | Must be valid email format |
| `@Size(max=N)` | String fields | Max character length |
| `@Min` / `@Max` | Numeric fields | Value range |

### 1.11 UUID Rules

- All PKs are `UUID` type in Java and `UUID PRIMARY KEY DEFAULT gen_random_uuid()` in DB
- Always use `GenerationType.UUID` — never `GenerationType.IDENTITY` or `AUTO`
- FK fields stored as `private UUID fieldName`, not entity references

### 1.12 Timestamp Rules

- Use `LocalDateTime` in Java (no timezone)
- `createdAt` → `@CreationTimestamp @Column(updatable = false)`
- `updatedAt` → `@UpdateTimestamp`
- `uploadedAt`, `predictedAt`, `generatedAt` → set explicitly by service at action time
- Never use `java.util.Date` or `java.sql.Timestamp`

### 1.13 Import Rules

- No wildcard imports (`import java.util.*` is forbidden)
- Organise: Java → Spring → Lombok → Jakarta → Hibernate → project-local

### 1.14 Comment Rules

- No inline comments explaining obvious code
- JavaDoc on all public service interface methods
- JavaDoc on all controller methods
- No TODO comments committed to main branch

---

## 2. React / TypeScript Standards

### 2.1 Naming

| Element | Convention | Example |
|---|---|---|
| Component file | PascalCase | `PredictionCard.tsx` |
| Component function | PascalCase | `function PredictionCard()` |
| Variable / state | camelCase | `isLoading`, `patientVisit` |
| Interface / type | PascalCase | `PredictionResponse`, `UserResponse` |
| Enum (TS) | PascalCase values | `VisitStatus.PENDING` |
| API service file | camelCase | `predictionService.ts` |
| Hook file | camelCase `use` prefix | `useAuth.ts`, `usePrediction.ts` |
| CSS module | camelCase | `predictionCard.module.css` |

### 2.2 TypeScript Interface Rules

- All interfaces in `src/types/` directory
- One file per domain: `user.types.ts`, `prediction.types.ts`
- Interfaces match JSON response shapes exactly (camelCase)
- No `any` type permitted
- Optional fields use `field?: Type` or `field: Type | null`

### 2.3 Folder Structure

```
src/
├── components/        Reusable UI components
├── pages/             Route-level page components
├── services/          Axios API call functions
├── types/             TypeScript interfaces
├── hooks/             Custom React hooks
├── context/           React context providers
├── utils/             Helper functions
└── assets/            Static files
```

---

## 3. Python / FastAPI Standards

### 3.1 Naming

| Element | Convention | Example |
|---|---|---|
| File | `snake_case` | `prediction_schema.py` |
| Function | `snake_case` | `run_prediction()` |
| Class (Pydantic) | PascalCase | `PredictionRequest`, `PredictionResponse` |
| Internal variable | `snake_case` | `image_path`, `model_output` |
| JSON alias | camelCase | `Field(alias="diseaseName")` |
| Constants | UPPER_SNAKE_CASE | `MODEL_VERSION` |

### 3.2 Pydantic Rules

- All models use `ConfigDict(populate_by_name=True)`
- All JSON-facing fields must have `Field(alias="camelCaseName")`
- Serialize with `model.model_dump(by_alias=True)` to produce camelCase JSON
- Never expose `snake_case` field names in JSON output

### 3.3 FastAPI Route Rules

- One router per domain: `predict.py`, `health.py`
- All routes return Pydantic response models
- Use `status_code=201` for creation endpoints

---

## 4. SQL / Database Standards

### 4.1 Naming

| Element | Convention | Example |
|---|---|---|
| Table | `snake_case` plural | `users`, `patient_visits` |
| Column | `snake_case` | `user_id`, `confidence_score` |
| Index | `idx_{table}_{column}` | `idx_users_email` |
| FK constraint | `fk_{table}_{ref_table}` | `fk_visits_users` |
| Check constraint | `chk_{table}_{rule}` | `chk_visit_status` |
| Primary key | `{entity}_id` | `user_id`, `visit_id` |

### 4.2 Migration Rules

- All DDL in `database/migrations/` directory
- One file per migration: `V1__create_users.sql`
- Never alter a frozen column name
- New columns require architect approval + `DECISIONS.md` entry

---

## 5. REST URL Standards

| Rule | Example |
|---|---|
| All paths kebab-case | `/patient-visits`, `/image-uploads` |
| Resource names plural | `/users`, `/predictions` |
| No verbs in URL | ❌ `/getUser`, ✅ `GET /users/{userId}` |
| Version prefix | `/api/v1/` |
| UUID path params | `/{visitId}`, `/{predictionId}` |
| Filter via query params | `?userId=&page=&size=` |
