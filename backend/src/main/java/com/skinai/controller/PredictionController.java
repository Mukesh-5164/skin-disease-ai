package com.skinai.controller;

import com.skinai.dto.prediction.CreatePredictionRequest;
import com.skinai.dto.prediction.PredictionResponse;
import com.skinai.service.PredictionService;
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
@RequestMapping("/api/v1/predictions")
@RequiredArgsConstructor
public class PredictionController {

    private final PredictionService predictionService;

    @PostMapping
    public ResponseEntity<PredictionResponse> createPrediction(@Valid @RequestBody CreatePredictionRequest request) {
        PredictionResponse response = predictionService.createPrediction(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{predictionId}")
    public ResponseEntity<PredictionResponse> getPredictionById(@PathVariable UUID predictionId) {
        PredictionResponse response = predictionService.getPredictionById(predictionId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/visit/{visitId}")
    public ResponseEntity<PredictionResponse> getPredictionByVisitId(@PathVariable UUID visitId) {
        PredictionResponse response = predictionService.getPredictionByVisitId(visitId);
        return ResponseEntity.ok(response);
    }
}
