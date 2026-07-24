package com.skinai.dto.prediction;

import com.skinai.entity.enums.SeverityLevel;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePredictionRequest {

    @NotNull(message = "Visit ID is required")
    private UUID visitId;

    @NotNull(message = "Image upload ID is required")
    private UUID imageUploadId;

    @NotBlank(message = "Disease name is required")
    private String diseaseName;

    @NotNull(message = "Confidence score is required")
    @DecimalMin(value = "0.0000", message = "Confidence score must be at least 0.0000")
    @DecimalMax(value = "1.0000", message = "Confidence score must not exceed 1.0000")
    private BigDecimal confidenceScore;

    @NotNull(message = "Severity level is required")
    private SeverityLevel severityLevel;

    private String gradCamImageUrl;

    @NotBlank(message = "Model version is required")
    private String modelVersion;

    private String topPredictions;
}
