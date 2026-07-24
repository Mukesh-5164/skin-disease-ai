package com.skinai.service;

import com.skinai.dto.history.UserHistoryResponse;
import com.skinai.dto.imageupload.ImageUploadResponse;
import com.skinai.dto.patientvisit.PatientVisitResponse;
import com.skinai.dto.prediction.PredictionResponse;
import com.skinai.dto.recommendation.RecommendationResponse;
import com.skinai.exception.ResourceNotFoundException;
import com.skinai.mapper.ImageUploadMapper;
import com.skinai.mapper.PatientVisitMapper;
import com.skinai.mapper.PredictionMapper;
import com.skinai.mapper.RecommendationMapper;
import com.skinai.repository.ImageUploadRepository;
import com.skinai.repository.PatientVisitRepository;
import com.skinai.repository.PredictionRepository;
import com.skinai.repository.RecommendationRepository;
import com.skinai.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HistoryService {

    private final UserRepository userRepository;
    private final PatientVisitRepository patientVisitRepository;
    private final ImageUploadRepository imageUploadRepository;
    private final PredictionRepository predictionRepository;
    private final RecommendationRepository recommendationRepository;

    private final PatientVisitMapper patientVisitMapper;
    private final ImageUploadMapper imageUploadMapper;
    private final PredictionMapper predictionMapper;
    private final RecommendationMapper recommendationMapper;

    @Transactional(readOnly = true)
    public UserHistoryResponse getUserHistory(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }

        List<PatientVisitResponse> visits = patientVisitRepository.findAllByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(patientVisitMapper::toResponse).collect(Collectors.toList());

        List<ImageUploadResponse> imageUploads = imageUploadRepository.findByUserId(userId)
                .stream().map(imageUploadMapper::toResponse).collect(Collectors.toList());

        List<PredictionResponse> predictions = visits.stream()
                .map(v -> predictionRepository.findByVisitId(v.getVisitId()).orElse(null))
                .filter(p -> p != null)
                .map(predictionMapper::toResponse)
                .collect(Collectors.toList());

        List<RecommendationResponse> recommendations = visits.stream()
                .map(v -> recommendationRepository.findByVisitId(v.getVisitId()).orElse(null))
                .filter(r -> r != null)
                .map(recommendationMapper::toResponse)
                .collect(Collectors.toList());

        return UserHistoryResponse.builder()
                .userId(userId)
                .visits(visits)
                .imageUploads(imageUploads)
                .predictions(predictions)
                .recommendations(recommendations)
                .build();
    }
}
