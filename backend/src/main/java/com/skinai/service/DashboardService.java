package com.skinai.service;

import com.skinai.dto.dashboard.DashboardStatsResponse;
import com.skinai.repository.PatientVisitRepository;
import com.skinai.repository.PredictionRepository;
import com.skinai.repository.RecommendationRepository;
import com.skinai.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UserRepository userRepository;
    private final PatientVisitRepository patientVisitRepository;
    private final PredictionRepository predictionRepository;
    private final RecommendationRepository recommendationRepository;

    @Transactional(readOnly = true)
    public DashboardStatsResponse getDashboardStats() {
        long totalUsers = userRepository.count();
        long totalVisits = patientVisitRepository.count();
        long totalPredictions = predictionRepository.count();
        long totalRecommendations = recommendationRepository.count();

        double successRate = totalVisits > 0 
                ? ((double) totalPredictions / totalVisits) * 100.0 
                : 0.0;

        return DashboardStatsResponse.builder()
                .totalUsers(totalUsers)
                .totalVisits(totalVisits)
                .totalPredictions(totalPredictions)
                .totalRecommendations(totalRecommendations)
                .predictionSuccessRate(Math.min(100.0, Math.round(successRate * 100.0) / 100.0))
                .build();
    }
}
