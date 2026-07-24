package com.skinai.service;

import com.skinai.dto.prediction.CreatePredictionRequest;
import com.skinai.dto.prediction.PredictionResponse;
import com.skinai.entity.PatientVisit;
import com.skinai.entity.Prediction;
import com.skinai.entity.enums.VisitStatus;
import com.skinai.exception.ResourceNotFoundException;
import com.skinai.mapper.PredictionMapper;
import com.skinai.repository.ImageUploadRepository;
import com.skinai.repository.PatientVisitRepository;
import com.skinai.repository.PredictionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PredictionService {

    private final PredictionRepository predictionRepository;
    private final PatientVisitRepository patientVisitRepository;
    private final ImageUploadRepository imageUploadRepository;
    private final PredictionMapper predictionMapper;

    /**
     * Stores AI Prediction results (called via FastAPI service integration or REST API).
     */
    @Transactional
    public PredictionResponse createPrediction(CreatePredictionRequest request) {
        PatientVisit visit = patientVisitRepository.findByVisitId(request.getVisitId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient visit not found with ID: " + request.getVisitId()));

        if (!imageUploadRepository.existsById(request.getImageUploadId())) {
            throw new ResourceNotFoundException("Image upload not found with ID: " + request.getImageUploadId());
        }

        Prediction prediction = predictionMapper.toEntity(request);
        Prediction savedPrediction = predictionRepository.save(prediction);

        // Update visit status to PROCESSING or COMPLETED
        visit.setStatus(VisitStatus.PROCESSING);
        patientVisitRepository.save(visit);

        return predictionMapper.toResponse(savedPrediction);
    }

    @Transactional(readOnly = true)
    public PredictionResponse getPredictionById(UUID predictionId) {
        Prediction prediction = predictionRepository.findByPredictionId(predictionId)
                .orElseThrow(() -> new ResourceNotFoundException("Prediction not found with ID: " + predictionId));
        return predictionMapper.toResponse(prediction);
    }

    @Transactional(readOnly = true)
    public PredictionResponse getPredictionByVisitId(UUID visitId) {
        Prediction prediction = predictionRepository.findByVisitId(visitId)
                .orElseThrow(() -> new ResourceNotFoundException("Prediction not found for visit ID: " + visitId));
        return predictionMapper.toResponse(prediction);
    }
}
