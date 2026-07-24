package com.skinai.service;

import com.skinai.dto.recommendation.CreateRecommendationRequest;
import com.skinai.dto.recommendation.RecommendationResponse;
import com.skinai.entity.PatientVisit;
import com.skinai.entity.Recommendation;
import com.skinai.entity.enums.VisitStatus;
import com.skinai.exception.ResourceNotFoundException;
import com.skinai.mapper.RecommendationMapper;
import com.skinai.repository.PatientVisitRepository;
import com.skinai.repository.PredictionRepository;
import com.skinai.repository.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final RecommendationRepository recommendationRepository;
    private final PredictionRepository predictionRepository;
    private final PatientVisitRepository patientVisitRepository;
    private final RecommendationMapper recommendationMapper;

    @Transactional
    public RecommendationResponse createRecommendation(CreateRecommendationRequest request) {
        if (!predictionRepository.existsById(request.getPredictionId())) {
            throw new ResourceNotFoundException("Prediction not found with ID: " + request.getPredictionId());
        }

        PatientVisit visit = patientVisitRepository.findByVisitId(request.getVisitId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient visit not found with ID: " + request.getVisitId()));

        Recommendation recommendation = recommendationMapper.toEntity(request);
        Recommendation savedRecommendation = recommendationRepository.save(recommendation);

        // Transition visit status to COMPLETED upon recommendation generation
        visit.setStatus(VisitStatus.COMPLETED);
        patientVisitRepository.save(visit);

        return recommendationMapper.toResponse(savedRecommendation);
    }

    @Transactional(readOnly = true)
    public RecommendationResponse getRecommendationById(UUID recommendationId) {
        Recommendation recommendation = recommendationRepository.findByRecommendationId(recommendationId)
                .orElseThrow(() -> new ResourceNotFoundException("Recommendation not found with ID: " + recommendationId));
        return recommendationMapper.toResponse(recommendation);
    }

    @Transactional(readOnly = true)
    public RecommendationResponse getRecommendationByPredictionId(UUID predictionId) {
        Recommendation recommendation = recommendationRepository.findByPredictionId(predictionId)
                .orElseThrow(() -> new ResourceNotFoundException("Recommendation not found for prediction ID: " + predictionId));
        return recommendationMapper.toResponse(recommendation);
    }
}
