# MODULE_ROADMAP.md — Implementation Roadmap
# Skin Disease AI Project
# Version: 1.0.0 | Last Updated: 2026-07-24

---

## Legend

| Symbol | Meaning |
|---|---|
| ✅ | Completed |
| 🔄 | In Progress |
| ⬜ | Pending |
| 🔒 | Blocked (depends on another task) |

---

## Layer 0 — Knowledge Base & Architecture

> Must be complete before any code is generated.

| Task | Status |
|---|---|
| `AGENTS.md` — Session entry point | ✅ |
| `PROJECT_SPEC.md` — IEEE specification | ✅ |
| `ARCHITECTURE.md` — System design | ✅ |
| `DATABASE_SCHEMA.md` — Schema with SQL DDL | ✅ |
| `VARIABLE_DICTIONARY.md` — Naming contract | ✅ |
| `API_CONTRACT.md` — All REST endpoints | ✅ |
| `CODING_STANDARD.md` — All coding rules | ✅ |
| `PROJECT_RULES.md` — Project constitution | ✅ |
| `MODULE_ROADMAP.md` — This document | ✅ |
| `DECISIONS.md` — Architecture decision log | ✅ |
| `PROMPT_RULES.md` — AI behaviour rules | ✅ |

---

## Layer 1 — Java Entities & Enums

> Package: `com.skinai.entity` / `com.skinai.entity.enums`

| File | Status | Notes |
|---|---|---|
| `entity/User.java` | ✅ | Generated 2026-07-24 |
| `entity/PatientVisit.java` | ✅ | Generated 2026-07-24 |
| `entity/ImageUpload.java` | ✅ | Generated 2026-07-24 |
| `entity/Prediction.java` | ✅ | Generated 2026-07-24 |
| `entity/Recommendation.java` | ✅ | Generated 2026-07-24 |
| `entity/enums/VisitStatus.java` | ✅ | Generated 2026-07-24 |
| `entity/enums/SeverityLevel.java` | ✅ | Generated 2026-07-24 |

**Git Commit Suggestion:**
```
feat(entity): add all JPA entities and enums

- User, PatientVisit, ImageUpload, Prediction, Recommendation
- VisitStatus and SeverityLevel enums
- All fields follow VARIABLE_DICTIONARY.md contract
```

---

## Layer 2 — DTOs (Request + Response)

> Package: `com.skinai.dto.request` / `com.skinai.dto.response`
> **ADR-010:** `RegisterResponse` and `LoginResponse` are distinct response types.
> `RegisterResponse` NEVER contains tokens. `LoginResponse` always contains tokens.

### Request DTOs

| File | Status | Dependencies |
|---|---|---|
| `dto/auth/RegisterRequest.java` | ✅ Generated 2026-07-24 | None |
| `dto/auth/LoginRequest.java` | ✅ Generated 2026-07-24 | None |
| `dto/auth/TokenRefreshRequest.java` | ⬜ | None |
| `dto/request/UserUpdateRequest.java` | ⬜ | None |
| `dto/request/PatientVisitCreateRequest.java` | ⬜ | None |

### Response DTOs

| File | Status | Dependencies |
|---|---|---|
| `dto/auth/RegisterResponse.java` | ✅ Generated 2026-07-24 | User entity — contains: userId, fullName, email, message |
| `dto/auth/LoginResponse.java` | ✅ Generated 2026-07-24 (Creds only) | None — contains: userId, fullName, email, authenticated, message |
| `dto/response/UserResponse.java` | ⬜ | User entity |
| `dto/response/PatientVisitResponse.java` | ⬜ | PatientVisit entity |
| `dto/response/ImageUploadResponse.java` | ⬜ | ImageUpload entity |
| `dto/response/PredictionResponse.java` | ⬜ | Prediction entity |
| `dto/response/RecommendationResponse.java` | ⬜ | Recommendation entity |
| `dto/response/HistoryResponse.java` | ⬜ | Multiple entities |

### Wrappers

| File | Status | Dependencies |
|---|---|---|
| `dto/response/ApiResponse.java` | ⬜ | None |
| `dto/response/PagedResponse.java` | ⬜ | None |

**Checklist:**
- [x] Auth DTOs use Lombok `@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder` (ADR-011 supersedes ADR-009)
- [ ] All non-auth request DTOs use Lombok classes
- [ ] All non-auth response DTOs use Lombok classes
- [ ] All request fields have Jakarta Validation annotations
- [x] No `password` field in any response DTO
- [x] `RegisterResponse` does NOT contain accessToken, refreshToken, tokenType, expiresIn
- [ ] `LoginResponse` contains accessToken, refreshToken, tokenType, expiresIn
- [x] All field names match `VARIABLE_DICTIONARY.md`

**Git Commit Suggestion:**
```
feat(dto): add all request and response DTOs

- Request: RegisterRequest, LoginRequest, UserUpdate, TokenRefresh, PatientVisitCreate
- Response: RegisterResponse, LoginResponse, UserResponse, PatientVisit,
           ImageUpload, Prediction, Recommendation, History
- Wrappers: ApiResponse<T>, PagedResponse<T>
- ADR-010: RegisterResponse and LoginResponse are distinct (SRP)
```

---

## Layer 3 — Repositories

> Package: `com.skinai.repository`

| File | Status | Dependencies |
|---|---|---|
| `repository/UserRepository.java` | ✅ Generated 2026-07-24 | User entity |
| `repository/PatientVisitRepository.java` | ⬜ | PatientVisit entity |
| `repository/ImageUploadRepository.java` | ⬜ | ImageUpload entity |
| `repository/PredictionRepository.java` | ⬜ | Prediction entity |
| `repository/RecommendationRepository.java` | ⬜ | Recommendation entity |

**Checklist:**
- [ ] All extend `JpaRepository<Entity, UUID>`
- [ ] Method names follow `findBy{FieldName}` convention
- [ ] Custom `@Query` annotated where Spring method names are too complex

**Git Commit Suggestion:**
```
feat(repository): add all Spring Data JPA repositories

- UserRepository, PatientVisitRepository, ImageUploadRepository
- PredictionRepository, RecommendationRepository
```

---

## Layer 4 — Exception Handling

> Package: `com.skinai.exception`

| File | Status | Dependencies |
|---|---|---|
| `exception/EmailAlreadyExistsException.java` | ✅ Generated 2026-07-24 | None |
| `exception/ResourceNotFoundException.java` | ✅ Generated 2026-07-24 | None |
| `dto/common/ErrorResponse.java` | ✅ Generated 2026-07-24 | None |
| `exception/GlobalExceptionHandler.java` | ✅ Generated 2026-07-24 | ErrorResponse |

**Git Commit Suggestion:**
```
feat(exception): add custom exceptions and global exception handler
```

---

## Layer 5 — Mappers

> Package: `com.skinai.mapper`

| File | Status | Dependencies |
|---|---|---|
| `mapper/UserMapper.java` | ✅ Generated 2026-07-24 | User entity, RegisterRequest, RegisterResponse |
| `mapper/PatientVisitMapper.java` | ⬜ | PatientVisit + PatientVisitResponse |
| `mapper/ImageUploadMapper.java` | ⬜ | ImageUpload + ImageUploadResponse |
| `mapper/PredictionMapper.java` | ⬜ | Prediction + PredictionResponse |
| `mapper/RecommendationMapper.java` | ⬜ | Recommendation + RecommendationResponse |

**Git Commit Suggestion:**
```
feat(mapper): add entity-to-DTO mappers for all domains
```

---

## Layer 6 — Security / JWT

> Package: `com.skinai.security`

| File | Status | Dependencies |
|---|---|---|
| `security/JwtService.java` | ✅ Generated 2026-07-24 | None |
| `security/JwtAuthenticationFilter.java` | ⬜ | JwtUtil |
| `security/CustomUserDetailsService.java` | ✅ Generated 2026-07-24 | UserRepository |
| `config/SecurityConfig.java` | ✅ Generated 2026-07-24 | PasswordEncoder, HttpSecurity |
| `config/CorsConfig.java` | ⬜ | None |

**Checklist:**
- [ ] Stateless session (no `HttpSession`)
- [ ] JWT signed with secret key (stored in `application.properties`)
- [ ] `accessToken` expiry: 15 minutes
- [ ] `refreshToken` expiry: 7 days
- [ ] `userId` and `email` embedded in JWT claims

**Git Commit Suggestion:**
```
feat(security): add JWT filter, UserDetailsService, and SecurityConfig
```

---

## Layer 7 — Services

> Package: `com.skinai.service` + `com.skinai.service.impl`

| File | Status | Dependencies |
|---|---|---|
| `service/AuthService.java` + impl | ⬜ | UserRepository, JwtUtil |
| `service/UserService.java` + impl | ⬜ | UserRepository, UserMapper |
| `service/PatientVisitService.java` + impl | ⬜ | PatientVisitRepository |
| `service/ImageUploadService.java` + impl | ⬜ | Supabase Storage util |
| `service/PredictionService.java` + impl | ⬜ | FastAPI call, PredictionRepository |
| `service/RecommendationService.java` + impl | ⬜ | Gemini SDK, RecommendationRepository |
| `service/HistoryService.java` + impl | ⬜ | Multiple repositories |

**Git Commit Suggestion:**
```
feat(service): add all service interfaces and implementations
```

---

## Layer 8 — Controllers

> Package: `com.skinai.controller`

| File | Status | Dependencies |
|---|---|---|
| `controller/AuthController.java` | ✅ Generated 2026-07-24 | AuthService |
| `controller/UserController.java` | ⬜ | UserService |
| `controller/PatientVisitController.java` | ⬜ | PatientVisitService |
| `controller/ImageUploadController.java` | ⬜ | ImageUploadService |
| `controller/PredictionController.java` | ⬜ | PredictionService |
| `controller/RecommendationController.java` | ⬜ | RecommendationService |
| `controller/HistoryController.java` | ⬜ | HistoryService |

**Git Commit Suggestion:**
```
feat(controller): add all REST controllers

- AuthController, UserController, PatientVisitController
- ImageUploadController, PredictionController
- RecommendationController, HistoryController
```

---

## Layer 9 — FastAPI AI Service

> Directory: `ai-service/`

| File | Status | Dependencies |
|---|---|---|
| `app/main.py` | ⬜ | None |
| `app/routes/predict.py` | ⬜ | schemas, services |
| `app/schemas/prediction_schema.py` | ⬜ | None |
| `app/services/model_service.py` | ⬜ | EfficientNet weights |
| `app/services/gradcam_service.py` | ⬜ | model_service |
| `app/services/storage_service.py` | ⬜ | supabase-py |
| `app/utils/image_utils.py` | ⬜ | None |
| `requirements.txt` | ⬜ | None |

**Checklist:**
- [ ] `POST /predict` returns all fields per `API_CONTRACT.md` § 11
- [ ] Pydantic aliases produce camelCase JSON
- [ ] Grad-CAM image uploaded to Supabase Storage
- [ ] `modelVersion` hardcoded and returned

**Git Commit Suggestion:**
```
feat(ai-service): add FastAPI prediction service

- EfficientNet-B3 inference
- Grad-CAM heatmap generation
- Supabase Storage upload
- POST /predict endpoint
```

---

## Layer 10 — React Frontend

> Directory: `frontend/src/`

| Area | Status | Dependencies |
|---|---|---|
| TypeScript types (`src/types/`) | ⬜ | API_CONTRACT.md |
| Axios config + interceptors | ⬜ | None |
| AuthContext + useAuth hook | ⬜ | AuthResponse type |
| Login page | ⬜ | AuthService |
| Register page | ⬜ | AuthService |
| Dashboard page | ⬜ | HistoryService |
| Visit creation + upload flow | ⬜ | PatientVisit + ImageUpload |
| Prediction result page | ⬜ | PredictionResponse |
| History list page | ⬜ | HistoryResponse |

**Git Commit Suggestion:**
```
feat(frontend): add React TypeScript SPA

- Auth flow (login, register)
- Visit creation and image upload
- Prediction and recommendation display
- History list with pagination
```

---

## Layer 11 — Database Migration SQL

> Directory: `database/migrations/`

| File | Status | Notes |
|---|---|---|
| `V1__create_users.sql` | ⬜ | |
| `V2__create_patient_visits.sql` | ⬜ | |
| `V3__create_image_uploads.sql` | ⬜ | |
| `V4__create_predictions.sql` | ⬜ | |
| `V5__create_recommendations.sql` | ⬜ | |
| `V6__create_indexes.sql` | ⬜ | All indexes |

**Git Commit Suggestion:**
```
feat(database): add Flyway/manual migration SQL files

- All 5 tables with constraints and indexes
- Matches DATABASE_SCHEMA.md exactly
```

---

## Layer 12 — Testing

> After all layers above are complete.

| Area | Status |
|---|---|
| Unit tests — Service layer | ⬜ |
| Integration tests — Controller layer | ⬜ |
| FastAPI endpoint tests | ⬜ |
| React component tests | ⬜ |

---

## Layer 13 — Deployment

| Task | Status |
|---|---|
| Spring Boot Docker image | ⬜ |
| FastAPI Docker image | ⬜ |
| React production build | ⬜ |
| Environment variables documented | ⬜ |
| Supabase production config | ⬜ |
| CI/CD pipeline | ⬜ |
