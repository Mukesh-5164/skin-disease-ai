package com.skinai.repository;

import com.skinai.entity.PatientVisit;
import com.skinai.entity.enums.VisitStatus;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PatientVisitRepository extends JpaRepository<PatientVisit, UUID> {

    Optional<PatientVisit> findByVisitId(UUID visitId);

    List<PatientVisit> findByUserId(UUID userId);

    List<PatientVisit> findAllByUserIdOrderByCreatedAtDesc(UUID userId);

    List<PatientVisit> findByStatus(VisitStatus status);

    boolean existsByVisitId(UUID visitId);
}
