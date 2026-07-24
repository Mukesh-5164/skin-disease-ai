# VARIABLE_DICTIONARY.md — Master Variable Dictionary
# Skin Disease AI Project
# Version: 1.0.0 | Status: FROZEN | Last Updated: 2026-07-24
#
# THIS IS THE MOST IMPORTANT FILE IN THE KNOWLEDGE BASE.
# No variable name may be used in any layer unless it appears here.
# No synonym, alias, or abbreviation is permitted.
# Any new variable requires architect approval and a version bump.

---

## 1. Casing Law (Universal)

| Layer | Rule | Example |
|---|---|---|
| PostgreSQL columns | `snake_case` | `user_id`, `confidence_score` |
| Java fields | `camelCase` | `userId`, `confidenceScore` |
| Java class names | `PascalCase` | `UserService`, `PredictionResponse` |
| Java packages | `lowercase.dot` | `com.skinai.entity` |
| React variables / state / props | `camelCase` | `userId`, `isLoading` |
| React component names | `PascalCase` | `PredictionCard`, `LoginForm` |
| Python Pydantic field aliases | `camelCase` | `imageUrl`, `confidenceScore` |
| Python internal variable names | `snake_case` | Only inside Python function bodies |
| JSON keys (all APIs) | `camelCase` | `"visitId"`, `"gradCamImageUrl"` |
| REST URL path segments | `kebab-case` | `/patient-visits`, `/image-uploads` |
| REST query parameters | `camelCase` | `?userId=&page=` |
| Gemini prompt JSON keys | `camelCase` | `diseaseName`, `patientAge` |

---

## 2. Authentication Variables

> No database table. Stateless JWT only.
> **ADR-010:** Registration and Login use separate response types.

### 2.1 RegisterRequest fields (input)

| Concept | JSON / Java / React | Notes |
|---|---|---|
| Full name | `fullName` | Validated: not blank, max 100 |
| Email address | `email` | Validated: not blank, valid format |
| Raw password (input only) | `password` | Never logged, never returned |
| Age in years | `age` | Validated: not null, 1–120 |
| Gender string | `gender` | Validated: not blank, max 20 |

### 2.2 RegisterResponse fields (output — NO tokens)

| Concept | JSON / Java / React | Notes |
|---|---|---|
| Created user UUID | `userId` | From `users.user_id` |
| User full name | `fullName` | From `users.full_name` |
| User email | `email` | From `users.email` |
| Confirmation message | `message` | e.g. `"Registration successful. Please log in."` |

> `RegisterResponse` MUST NOT contain `accessToken`, `refreshToken`, `tokenType`, or `expiresIn`.

### 2.3 LoginRequest fields (input)

| Concept | JSON / Java / React | Notes |
|---|---|---|
| Email address | `email` | Same field as `users.email` |
| Raw password (input only) | `password` | Never logged, never returned |

### 2.4 LoginResponse fields (output — tokens)

| Concept | JSON / Java / React | Notes |
|---|---|---|
| JWT access token | `accessToken` | 15-minute lifetime |
| JWT refresh token | `refreshToken` | 7-day lifetime, HttpOnly cookie |
| Token type string | `tokenType` | Always `"Bearer"` |
| Token expiry (seconds) | `expiresIn` | `900` (15 minutes) |

> `LoginResponse` is returned by both `POST /login` and `POST /refresh`.

**Forbidden for auth layer:** `token`, `jwt`, `bearerToken`, `authToken`, `jwtToken`, `access_token`, `refresh_token`, `expire`, `ttl`, `AuthResponse`

> `AuthResponse` is permanently retired. Use `RegisterResponse` or `LoginResponse` by name.

---

## 3. User Module Variables

> Database table: `users`

| Concept | DB Column | Java | React | JSON | Python Alias | Gemini |
|---|---|---|---|---|---|---|
| User primary key | `user_id` | `userId` | `userId` | `userId` | `userId` | `userId` |
| Full legal name | `full_name` | `fullName` | `fullName` | `fullName` | `fullName` | `fullName` |
| Email address | `email` | `email` | `email` | `email` | `email` | `email` |
| Stored password hash | `password` | `password` | *(never exposed)* | *(never returned)* | — | — |
| Age in years | `age` | `age` | `age` | `age` | `age` | *(as `patientAge`)* |
| Gender string | `gender` | `gender` | `gender` | `gender` | `gender` | *(as `patientGender`)* |
| Record creation time | `created_at` | `createdAt` | `createdAt` | `createdAt` | `createdAt` | — |
| Record last update time | `updated_at` | `updatedAt` | `updatedAt` | `updatedAt` | `updatedAt` | — |

**Gemini exception:** When building the Gemini prompt, `age` is passed as `patientAge` and `gender` as `patientGender`. These are **prompt-only aliases**. They are never stored in any column and never appear in any REST API response.

**Forbidden:** `id`, `uuid`, `patientId`, `username`, `name`, `personName`, `dob`, `dateOfBirth`, `sex`, `createdDate`, `modifiedAt`, `lastModified`

---

## 4. Patient Visit Variables

> Database table: `patient_visits`

| Concept | DB Column | Java | React | JSON | Python Alias |
|---|---|---|---|---|---|
| Visit primary key | `visit_id` | `visitId` | `visitId` | `visitId` | `visitId` |
| Owning user FK | `user_id` | `userId` | `userId` | `userId` | `userId` |
| Date of visit | `visit_date` | `visitDate` | `visitDate` | `visitDate` | `visitDate` |
| Visit processing status | `status` | `status` | `status` | `status` | `status` |
| Optional patient notes | `notes` | `notes` | `notes` | `notes` | `notes` |
| Record creation time | `created_at` | `createdAt` | `createdAt` | `createdAt` | `createdAt` |
| Record last update time | `updated_at` | `updatedAt` | `updatedAt` | `updatedAt` | `updatedAt` |

**Visit Status Enum (frozen):**
`PENDING` | `PROCESSING` | `COMPLETED` | `FAILED`

**Forbidden:** `sessionId`, `appointmentId`, `caseId`, `checkupId`, `visitStatus`, `date`

---

## 5. Image Upload Variables

> Database table: `image_uploads`

| Concept | DB Column | Java | React | JSON | Python Alias |
|---|---|---|---|---|---|
| Image upload primary key | `image_upload_id` | `imageUploadId` | `imageUploadId` | `imageUploadId` | `imageUploadId` |
| Owning visit FK | `visit_id` | `visitId` | `visitId` | `visitId` | `visitId` |
| Owning user FK | `user_id` | `userId` | `userId` | `userId` | `userId` |
| Public URL of original image | `original_image_url` | `originalImageUrl` | `originalImageUrl` | `originalImageUrl` | `originalImageUrl` |
| Public URL of processed image | `processed_image_url` | `processedImageUrl` | `processedImageUrl` | `processedImageUrl` | `processedImageUrl` |
| MIME type string | `mime_type` | `mimeType` | `mimeType` | `mimeType` | `mimeType` |
| File size in bytes | `file_size_bytes` | `fileSizeBytes` | `fileSizeBytes` | `fileSizeBytes` | `fileSizeBytes` |
| Upload completion time | `uploaded_at` | `uploadedAt` | `uploadedAt` | `uploadedAt` | `uploadedAt` |
| Record creation time | `created_at` | `createdAt` | `createdAt` | `createdAt` | `createdAt` |

**Forbidden:** `imageId`, `photoId`, `fileId`, `imgUrl`, `imageURL`, `fileUrl`, `imagePath`, `filePath`, `size`, `uploadDate`, `contentType`

---

## 6. Prediction Variables

> Database table: `predictions`

| Concept | DB Column | Java | React | JSON | Python Alias | Gemini |
|---|---|---|---|---|---|---|
| Prediction primary key | `prediction_id` | `predictionId` | `predictionId` | `predictionId` | `predictionId` | `predictionId` |
| Owning visit FK | `visit_id` | `visitId` | `visitId` | `visitId` | `visitId` | `visitId` |
| Owning image upload FK | `image_upload_id` | `imageUploadId` | `imageUploadId` | `imageUploadId` | `imageUploadId` | — |
| Top-1 predicted disease | `disease_name` | `diseaseName` | `diseaseName` | `diseaseName` | `diseaseName` | `diseaseName` |
| Model confidence 0.0–1.0 | `confidence_score` | `confidenceScore` | `confidenceScore` | `confidenceScore` | `confidenceScore` | `confidenceScore` |
| Severity classification | `severity_level` | `severityLevel` | `severityLevel` | `severityLevel` | `severityLevel` | `severityLevel` |
| Public URL of Grad-CAM | `grad_cam_image_url` | `gradCamImageUrl` | `gradCamImageUrl` | `gradCamImageUrl` | `gradCamImageUrl` | — |
| EfficientNet model version | `model_version` | `modelVersion` | `modelVersion` | `modelVersion` | `modelVersion` | — |
| When FastAPI returned result | `predicted_at` | `predictedAt` | `predictedAt` | `predictedAt` | `predictedAt` | — |
| Top-N class probabilities | `top_predictions` | `topPredictions` | `topPredictions` | `topPredictions` | `topPredictions` | `topPredictions` |
| Record creation time | `created_at` | `createdAt` | `createdAt` | `createdAt` | `createdAt` | — |

**Severity Level Enum (frozen):**
`MILD` | `MODERATE` | `SEVERE` | `CRITICAL`

**Forbidden:** `disease`, `label`, `className`, `result`, `score`, `accuracy`, `confidence`, `heatmapUrl`, `camUrl`, `gradcam`, `version`

---

## 7. Recommendation Variables

> Database table: `recommendations`

| Concept | DB Column | Java | React | JSON | Python Alias |
|---|---|---|---|---|---|
| Recommendation primary key | `recommendation_id` | `recommendationId` | `recommendationId` | `recommendationId` | `recommendationId` |
| Owning prediction FK | `prediction_id` | `predictionId` | `predictionId` | `predictionId` | `predictionId` |
| Owning visit FK | `visit_id` | `visitId` | `visitId` | `visitId` | `visitId` |
| Full Gemini recommendation | `recommendation_text` | `recommendationText` | `recommendationText` | `recommendationText` | `recommendationText` |
| Gemini model version used | `gemini_model_version` | `geminiModelVersion` | `geminiModelVersion` | `geminiModelVersion` | `geminiModelVersion` |
| When Gemini responded | `generated_at` | `generatedAt` | `generatedAt` | `generatedAt` | `generatedAt` |
| Record creation time | `created_at` | `createdAt` | `createdAt` | `createdAt` | `createdAt` |

**Forbidden:** `advice`, `suggestion`, `output`, `text`, `geminiResponse`, `aiResponse`, `geminiText`, `genAt`

---

## 8. History Variables (Aggregate — no own table)

| Concept | Java | React | JSON |
|---|---|---|---|
| Visit ID | `visitId` | `visitId` | `visitId` |
| Visit date | `visitDate` | `visitDate` | `visitDate` |
| Visit status | `status` | `status` | `status` |
| Original image URL | `originalImageUrl` | `originalImageUrl` | `originalImageUrl` |
| Grad-CAM image URL | `gradCamImageUrl` | `gradCamImageUrl` | `gradCamImageUrl` |
| Disease name | `diseaseName` | `diseaseName` | `diseaseName` |
| Confidence score | `confidenceScore` | `confidenceScore` | `confidenceScore` |
| Severity level | `severityLevel` | `severityLevel` | `severityLevel` |
| Recommendation text | `recommendationText` | `recommendationText` | `recommendationText` |
| Record creation time | `createdAt` | `createdAt` | `createdAt` |

---

## 9. Gemini Payload Variables

> These are the ONLY variables allowed in the Gemini prompt JSON.
> `patientAge` and `patientGender` are prompt-only — never stored in DB.

### Input to Gemini
```json
{
  "predictionId":    "uuid",
  "visitId":         "uuid",
  "diseaseName":     "Eczema",
  "confidenceScore": 0.9421,
  "severityLevel":   "MODERATE",
  "topPredictions":  [
    { "diseaseName": "Eczema",    "confidenceScore": 0.9421 },
    { "diseaseName": "Psoriasis", "confidenceScore": 0.0312 }
  ],
  "patientAge":    28,
  "patientGender": "Female",
  "fullName":      "Jane Doe"
}
```

### Output from Gemini
```json
{
  "recommendationText":  "Based on the analysis...",
  "geminiModelVersion":  "gemini-2.5-flash"
}
```

---

## 10. React State Variable Naming

```typescript
// Authentication
const [accessToken, setAccessToken]       = useState<string | null>(null);
const [isAuthenticated, setIsAuthenticated] = useState<boolean>(false);

// User
const [currentUser, setCurrentUser]       = useState<UserResponse | null>(null);

// Patient Visit
const [patientVisit, setPatientVisit]     = useState<PatientVisitResponse | null>(null);
const [patientVisits, setPatientVisits]   = useState<PatientVisitResponse[]>([]);

// Image Upload
const [uploadedImage, setUploadedImage]   = useState<File | null>(null);
const [imageUpload, setImageUpload]       = useState<ImageUploadResponse | null>(null);

// Prediction
const [prediction, setPrediction]         = useState<PredictionResponse | null>(null);

// Recommendation
const [recommendation, setRecommendation] = useState<RecommendationResponse | null>(null);

// History
const [historyList, setHistoryList]       = useState<HistoryResponse[]>([]);

// UI
const [isLoading, setIsLoading]           = useState<boolean>(false);
const [errorMessage, setErrorMessage]     = useState<string | null>(null);
```

---

## 11. Python Pydantic Variable Naming

> All Pydantic models use `Field(alias="camelCaseName")` for JSON I/O.
> Python internal variable names use `snake_case` but never cross a layer boundary.

```python
class PredictionRequest(BaseModel):
    model_config = ConfigDict(populate_by_name=True)
    visit_id:           UUID  = Field(alias="visitId")
    image_upload_id:    UUID  = Field(alias="imageUploadId")
    original_image_url: str   = Field(alias="originalImageUrl")

class TopPredictionItem(BaseModel):
    model_config = ConfigDict(populate_by_name=True)
    disease_name:    str   = Field(alias="diseaseName")
    confidence_score: float = Field(alias="confidenceScore")

class PredictionResponse(BaseModel):
    model_config = ConfigDict(populate_by_name=True)
    prediction_id:       UUID               = Field(alias="predictionId")
    visit_id:            UUID               = Field(alias="visitId")
    image_upload_id:     UUID               = Field(alias="imageUploadId")
    disease_name:        str                = Field(alias="diseaseName")
    confidence_score:    float              = Field(alias="confidenceScore")
    severity_level:      str                = Field(alias="severityLevel")
    grad_cam_image_url:  str                = Field(alias="gradCamImageUrl")
    model_version:       str                = Field(alias="modelVersion")
    predicted_at:        datetime           = Field(alias="predictedAt")
    top_predictions:     list[TopPredictionItem] = Field(alias="topPredictions")
```

---

## 12. Globally Forbidden Aliases

The following names are **permanently banned** from all layers:

| Banned Name | Use Instead |
|---|---|
| `id` | `userId`, `visitId`, `predictionId`, etc. |
| `uuid` | Domain-specific ID field |
| `token` | `accessToken` or `refreshToken` |
| `date` | `visitDate`, `uploadedAt`, `generatedAt`, etc. |
| `text` | `recommendationText` |
| `url` | `originalImageUrl`, `gradCamImageUrl` |
| `image` | `imageUploadId`, `originalImageUrl` |
| `status` (for predictions) | `severityLevel` (`status` belongs to PatientVisit only) |
| `score` | `confidenceScore` |
| `name` | `fullName`, `diseaseName` |
| `version` | `modelVersion`, `geminiModelVersion` |
| `result` | Use domain-specific response name |
| `data` | Use domain-specific name |
| `info` | Use domain-specific name |
| `obj` | Use domain-specific name |
| `temp` | Use domain-specific name |
| `patientName` | `fullName` |
| `personName` | `fullName` |
| `username` | `email` (email is the sole identity) |
| `disease` | `diseaseName` |
| `label` | `diseaseName` |
| `className` | `diseaseName` |
| `accuracy` | `confidenceScore` |
| `heatmapUrl` | `gradCamImageUrl` |
| `camUrl` | `gradCamImageUrl` |
| `gradcam` | `gradCamImageUrl` |
| `expire` | `expiresIn` |
| `ttl` | `expiresIn` |
| `bearerToken` | `accessToken` |
| `authToken` | `accessToken` |
| `jwtToken` | `accessToken` |
| `sessionId` | `visitId` |
| `appointmentId` | `visitId` |
| `caseId` | `visitId` |
