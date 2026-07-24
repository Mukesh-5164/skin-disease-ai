# API_CONTRACT.md — REST API Contract
# Skin Disease AI Project
# Version: 1.0.0 | Status: FROZEN | Last Updated: 2026-07-24

---

## 1. Global Rules

| Rule | Value |
|---|---|
| Base URL (dev) | `http://localhost:8080` |
| API prefix | `/api/v1` |
| Content-Type | `application/json` (except file upload: `multipart/form-data`) |
| Auth header | `Authorization: Bearer {accessToken}` |
| Response format | All responses wrapped in `ApiResponse<T>` |
| Timestamp format | ISO-8601: `"2025-01-01T12:00:00"` |
| UUID format | Standard UUID v4 string |
| Decimal format | `confidenceScore` as float `0.9421` |

---

## 2. Response Envelope

### Success Response
```json
{
  "success":   true,
  "message":   "Operation successful",
  "data":      { },
  "timestamp": "2025-01-01T12:00:00"
}
```

### Error Response
```json
{
  "success":   false,
  "message":   "Validation failed",
  "errors":    ["email: must not be blank", "password: must not be blank"],
  "timestamp": "2025-01-01T12:00:00"
}
```

---

## 3. HTTP Status Codes

| Code | Meaning | When Used |
|---|---|---|
| 200 | OK | Successful GET, PUT |
| 201 | Created | Successful POST (resource created) |
| 204 | No Content | Successful DELETE |
| 400 | Bad Request | Validation failure |
| 401 | Unauthorized | Missing or invalid token |
| 403 | Forbidden | Token valid but insufficient permissions |
| 404 | Not Found | Resource does not exist |
| 409 | Conflict | Duplicate resource (e.g. email already exists) |
| 422 | Unprocessable Entity | Business logic violation |
| 500 | Internal Server Error | Unexpected server error |

---

## 4. Authentication API

> **ADR-010 (2026-07-24):** Registration and authentication are separate endpoints.
> `POST /register` creates a user and returns `RegisterResponse`.
> `POST /login` authenticates and returns `LoginResponse` with JWT tokens.
> Registration NEVER issues JWT tokens.

---

### POST `/api/v1/auth/register`

**Responsibility:** Validate → Check duplicate email → BCrypt hash → Persist user → Return confirmation.
**Does NOT:** Generate JWT. Return tokens. Authenticate the user.

**Request Body:**
```json
{
  "fullName": "Jane Doe",
  "email":    "jane@example.com",
  "password": "SecurePass123!",
  "age":      28,
  "gender":   "Female"
}
```

**Validation Rules:**
| Field | Rule |
|---|---|
| fullName | Not blank, max 100 chars |
| email | Not blank, valid email format |
| password | Not blank, min 8 chars |
| age | Not null, min 1, max 120 |
| gender | Not blank, max 20 chars |

**Response — 201 Created:**
```json
{
  "success":   true,
  "message":   "User registered successfully",
  "data": {
    "userId":   "uuid",
    "fullName": "Jane Doe",
    "email":    "jane@example.com",
    "message":  "Registration successful. Please log in."
  },
  "timestamp": "2025-01-01T12:00:00"
}
```

**Error — 409 Conflict (duplicate email):**
```json
{ "success": false, "message": "Email already registered", "errors": [], "timestamp": "..." }
```

---

### POST `/api/v1/auth/login`

**Responsibility:** Verify credentials → Authenticate user → Generate JWT → Return tokens.

**Request Body:**
```json
{
  "email":    "jane@example.com",
  "password": "SecurePass123!"
}
```

**Response — 200 OK:**
```json
{
  "success":   true,
  "message":   "Login successful",
  "data": {
    "accessToken":  "eyJhbGci...",
    "refreshToken": "dGhpcyBp...",
    "tokenType":    "Bearer",
    "expiresIn":    900
  },
  "timestamp": "2025-01-01T12:00:00"
}
```

**Error — 401 Unauthorized:**
```json
{ "success": false, "message": "Invalid email or password", "errors": [], "timestamp": "..." }
```

---

### POST `/api/v1/auth/refresh`

**Request Body:**
```json
{ "refreshToken": "dGhpcyBp..." }
```

**Response — 200 OK:** Same shape as `/login` response (LoginResponse).

---

### POST `/api/v1/auth/logout`

**Header:** `Authorization: Bearer {accessToken}`
**Response — 204 No Content**

---

## 5. User API

### GET `/api/v1/users/{userId}`

**Response — 200 OK:**
```json
{
  "success": true,
  "message": "User retrieved successfully",
  "data": {
    "userId":    "uuid",
    "fullName":  "Jane Doe",
    "email":     "jane@example.com",
    "age":       28,
    "gender":    "Female",
    "createdAt": "2025-01-01T12:00:00",
    "updatedAt": "2025-01-01T12:00:00"
  },
  "timestamp": "..."
}
```

> Note: `password` is NEVER returned in any response.

---

### PUT `/api/v1/users/{userId}`

**Request Body:**
```json
{
  "fullName": "Jane Smith",
  "age":      29,
  "gender":   "Female"
}
```

> Note: Email and password updates require separate secure endpoints (future scope).

**Response — 200 OK:** Same shape as GET user response.

---

### DELETE `/api/v1/users/{userId}`

**Response — 204 No Content**

---

## 6. Patient Visit API

### POST `/api/v1/patient-visits`

**Request Body:**
```json
{
  "notes": "Rash on left forearm, appeared 3 days ago"
}
```

> `userId` is extracted from the JWT. `visitDate` is set server-side. `status` defaults to `PENDING`.

**Response — 201 Created:**
```json
{
  "success": true,
  "message": "Patient visit created successfully",
  "data": {
    "visitId":   "uuid",
    "userId":    "uuid",
    "visitDate": "2025-01-01T12:00:00",
    "status":    "PENDING",
    "notes":     "Rash on left forearm, appeared 3 days ago",
    "createdAt": "2025-01-01T12:00:00",
    "updatedAt": "2025-01-01T12:00:00"
  },
  "timestamp": "..."
}
```

---

### GET `/api/v1/patient-visits/{visitId}`

**Response — 200 OK:** Same shape as POST response data.

---

### GET `/api/v1/patient-visits?page=0&size=10`

**Response — 200 OK:**
```json
{
  "success": true,
  "message": "Visits retrieved successfully",
  "data": {
    "content":       [ { ...PatientVisitResponse... } ],
    "page":          0,
    "size":          10,
    "totalElements": 42,
    "totalPages":    5,
    "last":          false
  },
  "timestamp": "..."
}
```

---

### DELETE `/api/v1/patient-visits/{visitId}`

**Response — 204 No Content**

---

## 7. Image Upload API

### POST `/api/v1/image-uploads`

**Content-Type:** `multipart/form-data`

**Form Fields:**
| Field | Type | Required |
|---|---|---|
| `visitId` | UUID string | Yes |
| `file` | Binary image file | Yes |

**Validation:**
| Rule | Value |
|---|---|
| Allowed MIME types | image/jpeg, image/png, image/webp |
| Max file size | 10 MB (10485760 bytes) |

**Response — 201 Created:**
```json
{
  "success": true,
  "message": "Image uploaded successfully",
  "data": {
    "imageUploadId":     "uuid",
    "visitId":           "uuid",
    "userId":            "uuid",
    "originalImageUrl":  "https://supabase.co/storage/v1/object/public/skin-images/...",
    "processedImageUrl": null,
    "mimeType":          "image/jpeg",
    "fileSizeBytes":     204800,
    "uploadedAt":        "2025-01-01T12:00:00",
    "createdAt":         "2025-01-01T12:00:00"
  },
  "timestamp": "..."
}
```

---

### GET `/api/v1/image-uploads/{imageUploadId}`

**Response — 200 OK:** Same shape as POST response data.

---

## 8. Prediction API

### POST `/api/v1/predictions`

**Request Body:**
```json
{
  "visitId":       "uuid",
  "imageUploadId": "uuid"
}
```

> This triggers the full AI pipeline: FastAPI → EfficientNet-B3 → Grad-CAM → Gemini.
> This is a synchronous call. Frontend should show a loading state.

**Response — 201 Created:**
```json
{
  "success": true,
  "message": "Prediction generated successfully",
  "data": {
    "predictionId":     "uuid",
    "visitId":          "uuid",
    "imageUploadId":    "uuid",
    "diseaseName":      "Eczema",
    "confidenceScore":  0.9421,
    "severityLevel":    "MODERATE",
    "gradCamImageUrl":  "https://supabase.co/storage/v1/object/public/skin-images/gradcam/...",
    "modelVersion":     "efficientnet-b3-v1.2.0",
    "predictedAt":      "2025-01-01T12:00:05",
    "topPredictions": [
      { "diseaseName": "Eczema",    "confidenceScore": 0.9421 },
      { "diseaseName": "Psoriasis", "confidenceScore": 0.0312 },
      { "diseaseName": "Melanoma",  "confidenceScore": 0.0198 }
    ],
    "createdAt": "2025-01-01T12:00:05"
  },
  "timestamp": "..."
}
```

---

### GET `/api/v1/predictions/{predictionId}`

**Response — 200 OK:** Same shape as POST response data.

---

### GET `/api/v1/predictions?visitId={visitId}`

**Response — 200 OK:** `data` is a single `PredictionResponse` (one prediction per visit).

---

## 9. Recommendation API

### POST `/api/v1/recommendations`

**Request Body:**
```json
{
  "predictionId": "uuid",
  "visitId":      "uuid"
}
```

> This triggers Gemini. Should be called automatically after prediction.

**Response — 201 Created:**
```json
{
  "success": true,
  "message": "Recommendation generated successfully",
  "data": {
    "recommendationId":   "uuid",
    "predictionId":       "uuid",
    "visitId":            "uuid",
    "recommendationText": "Based on the analysis indicating Eczema with MODERATE severity...",
    "geminiModelVersion": "gemini-2.5-flash",
    "generatedAt":        "2025-01-01T12:00:08",
    "createdAt":          "2025-01-01T12:00:08"
  },
  "timestamp": "..."
}
```

---

### GET `/api/v1/recommendations/{recommendationId}`

**Response — 200 OK:** Same shape as POST response data.

---

### GET `/api/v1/recommendations?predictionId={predictionId}`

**Response — 200 OK:** `data` is a single `RecommendationResponse`.

---

## 10. History API

### GET `/api/v1/history?page=0&size=10`

**Response — 200 OK:**
```json
{
  "success": true,
  "message": "History retrieved successfully",
  "data": {
    "content": [
      {
        "visitId":            "uuid",
        "visitDate":          "2025-01-01T12:00:00",
        "status":             "COMPLETED",
        "originalImageUrl":   "https://...",
        "gradCamImageUrl":    "https://...",
        "diseaseName":        "Eczema",
        "confidenceScore":    0.9421,
        "severityLevel":      "MODERATE",
        "recommendationText": "Based on...",
        "createdAt":          "2025-01-01T12:00:00"
      }
    ],
    "page":          0,
    "size":          10,
    "totalElements": 15,
    "totalPages":    2,
    "last":          false
  },
  "timestamp": "..."
}
```

---

### GET `/api/v1/history/{visitId}`

**Response — 200 OK:** `data` is a single `HistoryResponse` object.

---

## 11. FastAPI Internal API (Spring Boot → FastAPI)

> Not exposed to the React frontend. Internal service-to-service call only.

### POST `http://localhost:8000/predict`

**Request Body (JSON):**
```json
{
  "visitId":          "uuid",
  "imageUploadId":    "uuid",
  "originalImageUrl": "https://supabase.co/..."
}
```

**Response (JSON):**
```json
{
  "predictionId":    "uuid",
  "visitId":         "uuid",
  "imageUploadId":   "uuid",
  "diseaseName":     "Eczema",
  "confidenceScore": 0.9421,
  "severityLevel":   "MODERATE",
  "gradCamImageUrl": "https://supabase.co/...",
  "modelVersion":    "efficientnet-b3-v1.2.0",
  "predictedAt":     "2025-01-01T12:00:05",
  "topPredictions": [
    { "diseaseName": "Eczema",    "confidenceScore": 0.9421 },
    { "diseaseName": "Psoriasis", "confidenceScore": 0.0312 }
  ]
}
```

> All field names are camelCase to maintain the universal JSON contract.
