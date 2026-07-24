package com.skinai.repository;

import com.skinai.entity.Prediction;
import com.skinai.entity.enums.SeverityLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PredictionRepository extends JpaRepository<Prediction, UUID> {

    Optional<Prediction> findByPredictionId(UUID predictionId);

    Optional<Prediction> findByVisitId(UUID visitId);

    List<Prediction> findByDiseaseName(String diseaseName);

    List<Prediction> findBySeverityLevel(SeverityLevel severityLevel);
}
