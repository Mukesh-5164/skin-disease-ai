package com.skinai.controller;

import com.skinai.dto.recommendation.CreateRecommendationRequest;
import com.skinai.dto.recommendation.RecommendationResponse;
import com.skinai.service.RecommendationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @PostMapping
    public ResponseEntity<RecommendationResponse> createRecommendation(@Valid @RequestBody CreateRecommendationRequest request) {
        RecommendationResponse response = recommendationService.createRecommendation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{recommendationId}")
    public ResponseEntity<RecommendationResponse> getRecommendationById(@PathVariable UUID recommendationId) {
        RecommendationResponse response = recommendationService.getRecommendationById(recommendationId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/prediction/{predictionId}")
    public ResponseEntity<RecommendationResponse> getRecommendationByPredictionId(@PathVariable UUID predictionId) {
        RecommendationResponse response = recommendationService.getRecommendationByPredictionId(predictionId);
        return ResponseEntity.ok(response);
    }
}
