package com.skinai.service;

import com.skinai.dto.patientvisit.CreatePatientVisitRequest;
import com.skinai.dto.patientvisit.PatientVisitResponse;
import com.skinai.dto.patientvisit.UpdatePatientVisitRequest;
import com.skinai.entity.PatientVisit;
import com.skinai.exception.ResourceNotFoundException;
import com.skinai.mapper.PatientVisitMapper;
import com.skinai.repository.PatientVisitRepository;
import com.skinai.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * PatientVisitService — Patient Visit Service Layer
 *
 * Responsibilities:
 * - Create a new patient visit for an authenticated user
 * - Fetch patient visit by ID
 * - Fetch all patient visits for a specific user
 * - Update patient visit status and notes
 * - Delete patient visit by ID
 *
 * Governing documents:
 *   ARCHITECTURE.md         § 2.4 — Service Layer Rules
 *   API_CONTRACT.md         § 6   — Patient Visit API
 *   VARIABLE_DICTIONARY.md  § 4   — Patient Visit Variables
 *   PROJECT_RULES.md        § 2.6 — Service Approval Rule
 */
@Service
@RequiredArgsConstructor
public class PatientVisitService {

    private final PatientVisitRepository patientVisitRepository;
    private final UserRepository userRepository;
    private final PatientVisitMapper patientVisitMapper;

    /**
     * Creates a new patient visit for the given user ID.
     */
    @Transactional
    public PatientVisitResponse createPatientVisit(CreatePatientVisitRequest request, UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }

        PatientVisit patientVisit = patientVisitMapper.toEntity(request, userId);
        PatientVisit savedVisit = patientVisitRepository.save(patientVisit);
        return patientVisitMapper.toResponse(savedVisit);
    }

    /**
     * Retrieves a single patient visit by its unique visit ID.
     */
    @Transactional(readOnly = true)
    public PatientVisitResponse getPatientVisitById(UUID visitId) {
        PatientVisit visit = patientVisitRepository.findByVisitId(visitId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient visit not found with ID: " + visitId));

        return patientVisitMapper.toResponse(visit);
    }

    /**
     * Retrieves all patient visits belonging to a specific user ID.
     */
    @Transactional(readOnly = true)
    public List<PatientVisitResponse> getPatientVisitsByUserId(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }

        return patientVisitRepository.findAllByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(patientVisitMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Updates an existing patient visit's status or notes.
     */
    @Transactional
    public PatientVisitResponse updatePatientVisit(UUID visitId, UpdatePatientVisitRequest request) {
        PatientVisit visit = patientVisitRepository.findByVisitId(visitId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient visit not found with ID: " + visitId));

        patientVisitMapper.updateEntity(request, visit);
        PatientVisit updatedVisit = patientVisitRepository.save(visit);

        return patientVisitMapper.toResponse(updatedVisit);
    }

    /**
     * Deletes a patient visit by its ID.
     */
    @Transactional
    public void deletePatientVisit(UUID visitId) {
        if (!patientVisitRepository.existsByVisitId(visitId)) {
            throw new ResourceNotFoundException("Patient visit not found with ID: " + visitId);
        }

        patientVisitRepository.deleteById(visitId);
    }
}
