package com.skinai.mapper;

import com.skinai.dto.prediction.CreatePredictionRequest;
import com.skinai.dto.prediction.PredictionResponse;
import com.skinai.entity.Prediction;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class PredictionMapper {

    public Prediction toEntity(CreatePredictionRequest request) {
        if (request == null) {
            return null;
        }
        return Prediction.builder()
                .visitId(request.getVisitId())
                .imageUploadId(request.getImageUploadId())
                .diseaseName(request.getDiseaseName())
                .confidenceScore(request.getConfidenceScore())
                .severityLevel(request.getSeverityLevel())
                .gradCamImageUrl(request.getGradCamImageUrl())
                .modelVersion(request.getModelVersion())
                .predictedAt(LocalDateTime.now())
                .topPredictions(request.getTopPredictions())
                .build();
    }

    public PredictionResponse toResponse(Prediction prediction) {
        if (prediction == null) {
            return null;
        }
        return PredictionResponse.builder()
                .predictionId(prediction.getPredictionId())
                .visitId(prediction.getVisitId())
                .imageUploadId(prediction.getImageUploadId())
                .diseaseName(prediction.getDiseaseName())
                .confidenceScore(prediction.getConfidenceScore())
                .severityLevel(prediction.getSeverityLevel())
                .gradCamImageUrl(prediction.getGradCamImageUrl())
                .modelVersion(prediction.getModelVersion())
                .predictedAt(prediction.getPredictedAt())
                .topPredictions(prediction.getTopPredictions())
                .createdAt(prediction.getCreatedAt())
                .build();
    }
}
