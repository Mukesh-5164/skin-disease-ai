# PROJECT_SPEC.md — Project Specification
# Skin Disease AI Project
# Version: 1.0.0 | Status: FROZEN | Last Updated: 2026-07-24

---

## 1. Project Title

**INTELLIGENT SKIN DISEASE IDENTIFICATION AND SEVERITY ANALYSIS USING
CONVOLUTIONAL NEURAL NETWORKS WITH GENERATIVE AI RECOMMENDATIONS**

---

## 2. Abstract

Skin diseases affect over 900 million people globally and remain one of the
most underdiagnosed medical conditions, particularly in regions with limited
access to dermatologists. This project presents an intelligent web-based
clinical decision support system that leverages Convolutional Neural Networks
(CNNs) — specifically EfficientNet-B3 — to classify skin diseases from
dermatoscopic images, assess severity levels, and generate personalised
treatment recommendations using Google Gemini generative AI.

The system integrates Gradient-weighted Class Activation Mapping (Grad-CAM)
for explainable AI visualisations, enabling clinicians to understand model
decisions. The architecture follows a microservices pattern, with a React
frontend, a Spring Boot REST API, and a FastAPI-based AI inference service.

---

## 3. Problem Statement

1. Dermatologist shortage — fewer than 1 per 100,000 people in rural areas.
2. Late-stage disease detection leads to complications and higher treatment cost.
3. Existing mobile apps lack clinical explainability (no Grad-CAM).
4. No system integrates CNN classification + severity scoring + AI-generated
   personalised recommendations in a single unified workflow.
5. Lack of structured patient visit history for long-term monitoring.

---

## 4. Objectives

| # | Objective |
|---|---|
| O1 | Build a CNN model using EfficientNet-B3 to classify ≥10 skin disease classes with ≥85% validation accuracy |
| O2 | Implement Grad-CAM to generate explainable visual heatmaps for every prediction |
| O3 | Classify disease severity into four levels: MILD, MODERATE, SEVERE, CRITICAL |
| O4 | Integrate Google Gemini to generate structured personalised treatment recommendations |
| O5 | Build a secure REST API using Spring Boot 3.5.x with JWT authentication |
| O6 | Build a React + TypeScript frontend with a complete patient visit management workflow |
| O7 | Persist all visits, predictions, and recommendations in PostgreSQL via Supabase |
| O8 | Store all images (original + Grad-CAM heatmaps) in Supabase Storage |
| O9 | Provide full patient history with filterable visit records |
| O10 | Meet IEEE final year project standards for code quality, documentation, and architecture |

---

## 5. Functional Requirements

### 5.1 Authentication
- FR-AUTH-01: User can register with fullName, email, password, age, gender
- FR-AUTH-02: Registration validates input, checks duplicate email, BCrypt-hashes password, saves user, and returns RegisterResponse (userId, fullName, email, message)
- FR-AUTH-03: Registration DOES NOT generate or return JWT tokens
- FR-AUTH-04: User can log in with email + password and receive LoginResponse (accessToken, refreshToken, tokenType, expiresIn)
- FR-AUTH-05: Access token expires in 15 minutes; refresh token in 7 days
- FR-AUTH-06: User can refresh tokens using a valid refresh token
- FR-AUTH-07: User can log out (token invalidation)
- FR-AUTH-08: React redirects user to login page after successful registration

### 5.2 Patient Visit Management
- FR-VISIT-01: Authenticated user can create a new patient visit
- FR-VISIT-02: System assigns status PENDING on visit creation
- FR-VISIT-03: User can view all their visits with pagination
- FR-VISIT-04: User can view a single visit in full detail
- FR-VISIT-05: Visit status transitions: PENDING → PROCESSING → COMPLETED | FAILED

### 5.3 Image Upload
- FR-IMG-01: User can upload a skin image (JPEG, PNG, WEBP) for a given visit
- FR-IMG-02: Image is stored in Supabase Storage; URL persisted in image_uploads
- FR-IMG-03: System validates file type and file size (max 10 MB)
- FR-IMG-04: System returns originalImageUrl after successful upload

### 5.4 AI Prediction
- FR-PRED-01: System sends originalImageUrl to FastAPI for inference
- FR-PRED-02: EfficientNet-B3 classifies the image and returns top-N predictions
- FR-PRED-03: System returns diseaseName, confidenceScore, severityLevel
- FR-PRED-04: System generates a Grad-CAM heatmap and stores it as gradCamImageUrl
- FR-PRED-05: Prediction is persisted in the predictions table

### 5.5 AI Recommendation
- FR-REC-01: System calls Gemini with predictionId, diseaseName, severityLevel,
             confidenceScore, topPredictions, patientAge, patientGender, fullName
- FR-REC-02: Gemini returns recommendationText and geminiModelVersion
- FR-REC-03: Recommendation is persisted in the recommendations table

### 5.6 History
- FR-HIST-01: User can view all past visits with prediction + recommendation summaries
- FR-HIST-02: History is paginated (default 10 per page)
- FR-HIST-03: User can filter history by date range and severityLevel

---

## 6. Non-Functional Requirements

| ID | Requirement | Target |
|---|---|---|
| NFR-01 | API response time (prediction excluded) | < 500ms p95 |
| NFR-02 | AI inference time (FastAPI) | < 10 seconds |
| NFR-03 | Image upload size limit | 10 MB max |
| NFR-04 | JWT access token lifetime | 15 minutes |
| NFR-05 | JWT refresh token lifetime | 7 days |
| NFR-06 | Model classification accuracy | ≥ 85% on validation set |
| NFR-07 | Database | Supabase PostgreSQL (hosted) |
| NFR-08 | Storage | Supabase Storage bucket |
| NFR-09 | Authentication | Stateless JWT (no server-side sessions) |
| NFR-10 | CORS | Restricted to frontend origin |

---

## 7. Technology Stack

| Layer | Technology | Version |
|---|---|---|
| Frontend | React | 18+ |
| Frontend Language | TypeScript | 5+ |
| Backend Framework | Spring Boot | 3.5.x |
| Backend Language | Java | 21 (LTS) |
| ORM | Spring Data JPA + Hibernate | 6.x |
| Validation | Jakarta Validation | 3.x |
| Boilerplate reduction | Lombok | Latest |
| Database | PostgreSQL | 15+ (via Supabase) |
| Storage | Supabase Storage | — |
| AI Inference | FastAPI | 0.110+ |
| AI Language | Python | 3.11+ |
| CNN Model | EfficientNet-B3 | PyTorch / TensorFlow |
| Explainability | Grad-CAM | pytorch-grad-cam |
| Generative AI | Google Gemini | gemini-2.5-flash |
| Auth | JWT (stateless) | JJWT / Spring Security |

---

## 8. Project Modules

| # | Module | Responsibility |
|---|---|---|
| 1 | Authentication | Register, login, token refresh, logout |
| 2 | User | Profile management |
| 3 | Patient Visit | Create and manage visit sessions |
| 4 | Image Upload | Upload image to Supabase Storage |
| 5 | AI Prediction | EfficientNet-B3 inference + Grad-CAM |
| 6 | AI Recommendation | Gemini recommendation generation |
| 7 | History | Paginated visit history with full detail |
| 8 | Dashboard | Aggregated statistics (future) |

---

## 9. Complete Application Workflow

```
Step 1  User registers / logs in → receives accessToken + refreshToken

Step 2  User creates a Patient Visit → visitId assigned, status = PENDING

Step 3  User uploads a skin image →
        - Stored in Supabase Storage
        - originalImageUrl saved in image_uploads
        - imageUploadId returned

Step 4  System triggers AI Pipeline →
        - Spring Boot calls FastAPI with originalImageUrl + visitId + imageUploadId
        - FastAPI runs EfficientNet-B3 inference
        - FastAPI generates Grad-CAM heatmap
        - Uploads heatmap to Supabase Storage
        - Returns: diseaseName, confidenceScore, severityLevel,
                   gradCamImageUrl, modelVersion, topPredictions
        - Spring Boot saves Prediction to DB
        - Visit status → PROCESSING

Step 5  System triggers Gemini →
        - Spring Boot calls Gemini API with prediction data + patient demographics
        - Gemini returns recommendationText + geminiModelVersion
        - Spring Boot saves Recommendation to DB
        - Visit status → COMPLETED

Step 6  React displays results →
        - Original image + Grad-CAM overlay
        - Disease name + confidence score + severity badge
        - Full recommendation text

Step 7  User views History →
        - Paginated list of all past visits
        - Each row shows: visitDate, diseaseName, severityLevel, status
```

---

## 10. Expected Output

- A fully functional web application deployable on any cloud platform
- CNN model with ≥ 85% accuracy, packaged as a FastAPI microservice
- Grad-CAM heatmaps providing clinical explainability
- AI-generated personalised treatment recommendations via Gemini
- Complete patient history with filterable records
- IEEE-standard project report and documentation

---

## 11. Future Scalability

| Feature | Approach |
|---|---|
| Multi-role (Doctor/Admin) | Add `role` column to `users` |
| Appointment booking | New `appointments` table |
| Push notifications | New `notifications` table |
| Mobile app | Same REST API; React Native or Flutter frontend |
| Telemedicine | WebRTC integration via new module |
| Multi-language | i18n on React frontend |
| Model upgrade | Replace EfficientNet-B3 via `modelVersion` field |
| Analytics dashboard | Read-only aggregate queries on history |

> See `DECISIONS.md` for all architectural decisions and their rationale.
> See `ARCHITECTURE.md` for the complete system design.
