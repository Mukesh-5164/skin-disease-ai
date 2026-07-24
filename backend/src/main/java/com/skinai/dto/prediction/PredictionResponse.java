package com.skinai.dto.prediction;

import com.skinai.entity.enums.SeverityLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PredictionResponse {

    private UUID predictionId;
    private UUID visitId;
    private UUID imageUploadId;
    private String diseaseName;
    private BigDecimal confidenceScore;
    private SeverityLevel severityLevel;
    private String gradCamImageUrl;
    private String modelVersion;
    private LocalDateTime predictedAt;
    private String topPredictions;
    private LocalDateTime createdAt;
}
