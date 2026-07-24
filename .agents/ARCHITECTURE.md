# ARCHITECTURE.md — System Architecture
# Skin Disease AI Project
# Version: 1.0.0 | Status: FROZEN | Last Updated: 2026-07-24

---

## 1. High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        USER BROWSER                             │
│                   React + TypeScript (SPA)                      │
└────────────────────────────┬────────────────────────────────────┘
                             │ HTTPS REST (JSON / multipart)
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                   SPRING BOOT 3.5.x (Java 21)                   │
│              REST API  |  JWT Auth  |  Business Logic           │
│                                                                 │
│  AuthController        UserController      PatientVisitController│
│  ImageUploadController PredictionController RecommendationCtrl  │
│  HistoryController                                              │
└──────────┬─────────────────────────────────────┬───────────────┘
           │ Spring Data JPA (Hibernate 6)         │ HTTP REST call
           ▼                                       ▼
┌──────────────────────┐               ┌───────────────────────────┐
│   Supabase           │               │  FastAPI (Python 3.11)    │
│   PostgreSQL 15      │               │  AI Inference Service     │
│                      │               │                           │
│  users               │               │  POST /predict            │
│  patient_visits      │               │  EfficientNet-B3          │
│  image_uploads       │               │  Grad-CAM                 │
│  predictions         │               │  Supabase Storage upload  │
│  recommendations     │               │                           │
└──────────────────────┘               └────────────┬──────────────┘
                                                    │ HTTP (Gemini SDK)
           ┌────────────────────────────────────────▼──────────────┐
           │              Google Gemini API                         │
           │          gemini-2.5-flash model                        │
           │   Input:  diseaseName, severityLevel, patientAge, etc. │
           │   Output: recommendationText, geminiModelVersion       │
           └───────────────────────────────────────────────────────┘

           ┌───────────────────────────────────────────────────────┐
           │              Supabase Storage                          │
           │   Bucket: skin-images                                  │
           │   originalImageUrl  (uploaded by Spring Boot)          │
           │   gradCamImageUrl   (uploaded by FastAPI)              │
           └───────────────────────────────────────────────────────┘
```

---

## 2. Layer-by-Layer Responsibilities

### 2.1 React Frontend (Port: 3000)

| Responsibility | Details |
|---|---|
| User interface | All pages: Register, Login, Dashboard, Upload, Results, History |
| Auth state | Stores accessToken in memory; refreshToken in HttpOnly cookie |
| API calls | Axios with request interceptor for Authorization header |
| Image display | Shows originalImageUrl and gradCamImageUrl side by side |
| TypeScript types | Strict interfaces matching API_CONTRACT.md response shapes |

**Key pages:**
- `/login` — Login form
- `/register` — Registration form
- `/dashboard` — Overview stats
- `/visits/new` — Create visit + upload image
- `/visits/:visitId` — Full prediction + recommendation result
- `/history` — Paginated history list

---

### 2.2 Spring Boot REST API (Port: 8080)

| Responsibility | Details |
|---|---|
| Authentication | Issues and validates JWT tokens via Spring Security |
| Request routing | 7 controllers, each mapped to a base path |
| Input validation | Jakarta Validation annotations on all request DTOs |
| Business logic | Service layer orchestrates DB + external API calls |
| DB access | Spring Data JPA repositories |
| FastAPI call | RestClient / WebClient HTTP call to FastAPI |
| Gemini call | Google Gemini Java SDK |
| Error handling | Global `@RestControllerAdvice` exception handler |
| Response wrapping | All responses wrapped in `ApiResponse<T>` envelope |

**Package structure:**
```
com.skinai
├── config/          ← Security config, CORS, beans
├── controller/      ← 7 controllers
├── dto/
│   ├── request/     ← Java records (input validation)
│   └── response/    ← Java records (output shape)
├── entity/
│   └── enums/       ← VisitStatus, SeverityLevel
├── exception/       ← Custom exceptions + global handler
├── mapper/          ← Entity ↔ DTO mapping
├── repository/      ← 5 JPA repositories
├── security/        ← JWT filter, UserDetailsService
├── service/
│   └── impl/        ← Business logic implementations
└── util/            ← Storage util, Gemini util
```

---

### 2.3 FastAPI AI Service (Port: 8000)

| Responsibility | Details |
|---|---|
| Receive prediction request | `POST /predict` with `originalImageUrl` + `visitId` + `imageUploadId` |
| Download image | Fetch from `originalImageUrl` |
| Run EfficientNet-B3 | Classify skin disease, return top-N predictions |
| Run Grad-CAM | Generate heatmap overlay image |
| Upload heatmap | Upload Grad-CAM image to Supabase Storage |
| Return result | `diseaseName`, `confidenceScore`, `severityLevel`, `gradCamImageUrl`, `modelVersion`, `predictedAt`, `topPredictions` |

**Folder structure:**
```
ai-service/
├── app/
│   ├── main.py          ← FastAPI app entry
│   ├── routes/
│   │   └── predict.py   ← POST /predict endpoint
│   ├── schemas/
│   │   └── prediction_schema.py ← Pydantic request/response
│   ├── services/
│   │   ├── model_service.py     ← EfficientNet inference
│   │   ├── gradcam_service.py   ← Grad-CAM generation
│   │   └── storage_service.py   ← Supabase Storage upload
│   └── utils/
│       └── image_utils.py       ← Image preprocessing
├── models/              ← Saved model weights
├── weights/             ← EfficientNet-B3 weights
└── requirements.txt
```

---

### 2.4 EfficientNet-B3 CNN Model

| Property | Value |
|---|---|
| Architecture | EfficientNet-B3 |
| Input size | 300×300 RGB image |
| Output | Softmax probabilities over disease classes |
| Training | Fine-tuned on HAM10000 / ISIC dataset |
| Stored as | `.pt` or `.h5` weights in `ai-service/weights/` |
| Version tracking | Returned in `modelVersion` field |

**Disease classes (minimum set):**
Melanoma, Melanocytic Nevi, Basal Cell Carcinoma, Actinic Keratosis,
Benign Keratosis, Dermatofibroma, Vascular Lesion, Squamous Cell Carcinoma,
Eczema, Psoriasis

---

### 2.5 Grad-CAM Explainability Layer

| Property | Value |
|---|---|
| Library | `pytorch-grad-cam` |
| Target layer | Last convolutional layer of EfficientNet-B3 |
| Output | Colour heatmap overlaid on original image |
| Stored as | PNG → Supabase Storage → `gradCamImageUrl` |
| Purpose | Tells clinician which skin region influenced the prediction |

---

### 2.6 Google Gemini Integration

| Property | Value |
|---|---|
| Model | `gemini-2.5-flash` |
| Called by | Spring Boot `RecommendationServiceImpl` |
| Input | Structured prompt: diseaseName, severityLevel, confidenceScore, patientAge, patientGender, fullName, topPredictions |
| Output | `recommendationText` (free-form clinical recommendation) |
| Version recorded | `geminiModelVersion` stored in `recommendations` table |

> See `VARIABLE_DICTIONARY.md` § Gemini Payload for exact field names.

---

### 2.7 Supabase

| Component | Purpose |
|---|---|
| PostgreSQL 15 | All relational data (5 tables) |
| Supabase Storage | Binary image files (original + Grad-CAM) |
| Connection | Spring Boot via JDBC URL; FastAPI via `supabase-py` SDK |

---

## 3. Request Flow — Complete Trace

```
① User clicks "Analyse Image" in React

② React → POST /api/v1/image-uploads (multipart: visitId + file)
   Spring Boot ImageUploadController
   → ImageUploadService.uploadImage()
   → Uploads file to Supabase Storage
   → Saves ImageUpload record (originalImageUrl)
   → Returns ImageUploadResponse

③ React → POST /api/v1/predictions (body: {visitId, imageUploadId})
   Spring Boot PredictionController
   → PredictionService.runPrediction()
   → Sets PatientVisit.status = PROCESSING
   → Calls FastAPI POST /predict
       FastAPI: downloads image → EfficientNet-B3 → Grad-CAM
       FastAPI: uploads heatmap to Supabase Storage
       FastAPI: returns PredictionResponse JSON
   → Saves Prediction record to DB
   → Calls RecommendationService.generateRecommendation()
       → Calls Gemini API with prediction + patient data
       → Saves Recommendation record to DB
   → Sets PatientVisit.status = COMPLETED
   → Returns full PredictionResponse + RecommendationResponse to React

④ React renders:
   - Original image (originalImageUrl)
   - Grad-CAM heatmap (gradCamImageUrl)
   - Disease: diseaseName (confidenceScore%)
   - Severity: severityLevel badge
   - Recommendation: recommendationText
```

---

## 4. Security Architecture

### 4.1 Authentication Flow (ADR-010 — Two Separate Endpoints)

```
── REGISTRATION FLOW ──────────────────────────────────────────────────

React (Register Form)
  │  POST /api/v1/auth/register
  │  Body: { fullName, email, password, age, gender }
  ▼
AuthController.register()
  │  @Valid RegisterRequest
  ▼
AuthService.register()
  │  1. Check existsByEmail → throw DuplicateEmailException if true
  │  2. BCrypt.hash(password)
  │  3. Build User entity
  │  4. userRepository.save(user)
  │  5. Return RegisterResponse { userId, fullName, email, message }
  ▼
React receives RegisterResponse
  │  Displays: "Registration successful. Please log in."
  └─ Redirects to /login

── LOGIN FLOW ──────────────────────────────────────────────────────────

React (Login Form)
  │  POST /api/v1/auth/login
  │  Body: { email, password }
  ▼
AuthController.login()
  │  @Valid LoginRequest
  ▼
AuthService.login()
  │  1. findByEmail → throw UnauthorizedException if not found
  │  2. BCrypt.matches(rawPassword, hashedPassword)
  │  3. Generate accessToken (15 min)
  │  4. Generate refreshToken (7 days)
  │  5. Return LoginResponse { accessToken, refreshToken, tokenType, expiresIn }
  ▼
React stores accessToken in memory
React stores refreshToken in HttpOnly cookie

── PROTECTED REQUEST FLOW ──────────────────────────────────────────────

React
  │  Authorization: Bearer {accessToken}
  ▼
Spring Security JwtAuthenticationFilter
  │  Validates token signature + expiry
  ▼
SecurityContextHolder (authenticated user)
  │
  ▼
Controller → Service (userId extracted from JWT claims)
```

### 4.2 Token Specification

| Token | Lifetime | Storage | Transport |
|---|---|---|---|
| `accessToken` | 15 minutes | React memory (in-memory) | `Authorization: Bearer` header |
| `refreshToken` | 7 days | HttpOnly cookie | Cookie (auto-sent by browser) |

- Stateless: No server-side session store
- Signing: HS256 with secret from `JWT_SECRET` environment variable
- JWT claims: `userId`, `email`, `iat`, `exp`
- CORS: Restricted to `http://localhost:3000` (dev) and prod origin

---

## 5. Deployment Architecture (Target)

```
┌──────────────┐    ┌─────────────────┐    ┌──────────────────┐
│   Vercel     │    │  Railway / Fly.io│    │  Modal / Render  │
│  React SPA   │───▶│  Spring Boot API │───▶│  FastAPI + Model │
└──────────────┘    └─────────────────┘    └──────────────────┘
                             │                        │
                             ▼                        ▼
                    ┌─────────────────────────────────────┐
                    │           Supabase                  │
                    │   PostgreSQL  |  Storage             │
                    └─────────────────────────────────────┘
```

> See `MODULE_ROADMAP.md` Module 8 for deployment checklist.
