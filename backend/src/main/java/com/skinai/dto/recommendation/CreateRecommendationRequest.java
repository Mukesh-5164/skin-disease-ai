package com.skinai.dto.recommendation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateRecommendationRequest {

    @NotNull(message = "Prediction ID is required")
    private UUID predictionId;

    @NotNull(message = "Visit ID is required")
    private UUID visitId;

    @NotBlank(message = "Recommendation text is required")
    private String recommendationText;

    @NotBlank(message = "Gemini model version is required")
    private String geminiModelVersion;
}
