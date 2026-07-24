package com.skinai.repository;

import com.skinai.entity.Recommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RecommendationRepository extends JpaRepository<Recommendation, UUID> {

    Optional<Recommendation> findByRecommendationId(UUID recommendationId);

    Optional<Recommendation> findByPredictionId(UUID predictionId);

    Optional<Recommendation> findByVisitId(UUID visitId);
}
