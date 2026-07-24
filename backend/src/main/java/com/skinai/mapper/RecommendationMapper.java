package com.skinai.mapper;

import com.skinai.dto.recommendation.CreateRecommendationRequest;
import com.skinai.dto.recommendation.RecommendationResponse;
import com.skinai.entity.Recommendation;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class RecommendationMapper {

    public Recommendation toEntity(CreateRecommendationRequest request) {
        if (request == null) {
            return null;
        }
        return Recommendation.builder()
                .predictionId(request.getPredictionId())
                .visitId(request.getVisitId())
                .recommendationText(request.getRecommendationText())
                .geminiModelVersion(request.getGeminiModelVersion())
                .generatedAt(LocalDateTime.now())
                .build();
    }

    public RecommendationResponse toResponse(Recommendation recommendation) {
        if (recommendation == null) {
            return null;
        }
        return RecommendationResponse.builder()
                .recommendationId(recommendation.getRecommendationId())
                .predictionId(recommendation.getPredictionId())
                .visitId(recommendation.getVisitId())
                .recommendationText(recommendation.getRecommendationText())
                .geminiModelVersion(recommendation.getGeminiModelVersion())
                .generatedAt(recommendation.getGeneratedAt())
                .createdAt(recommendation.getCreatedAt())
                .build();
    }
}
