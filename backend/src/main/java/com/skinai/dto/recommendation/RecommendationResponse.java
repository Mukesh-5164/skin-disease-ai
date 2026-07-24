package com.skinai.dto.recommendation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecommendationResponse {

    private UUID recommendationId;
    private UUID predictionId;
    private UUID visitId;
    private String recommendationText;
    private String geminiModelVersion;
    private LocalDateTime generatedAt;
    private LocalDateTime createdAt;
}
