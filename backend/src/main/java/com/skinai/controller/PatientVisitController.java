package com.skinai.controller;

import com.skinai.dto.patientvisit.CreatePatientVisitRequest;
import com.skinai.dto.patientvisit.PatientVisitResponse;
import com.skinai.dto.patientvisit.UpdatePatientVisitRequest;
import com.skinai.service.PatientVisitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * PatientVisitController — Patient Visit Controller Layer
 *
 * REST Controller handling endpoints under /api/v1/patient-visits.
 * Directs HTTP requests to PatientVisitService. Contains zero business logic.
 *
 * Governing documents:
 *   API_CONTRACT.md         § 6   — Patient Visit API
 *   PROJECT_RULES.md        § 2.7 — Controller Approval Rule
 */
@RestController
@RequestMapping("/api/v1/patient-visits")
@RequiredArgsConstructor
public class PatientVisitController {

    private final PatientVisitService patientVisitService;

    /**
     * Creates a new patient visit.
     *
     * TODO: Future Security Migration — Replace @RequestParam UUID userId with the
     * authenticated user ID extracted from Spring Security SecurityContext
     * via @AuthenticationPrincipal / JwtAuthenticationFilter once JWT protection is activated.
     */
    @PostMapping
    public ResponseEntity<PatientVisitResponse> createPatientVisit(
            @Valid @RequestBody CreatePatientVisitRequest request,
            @RequestParam UUID userId) {
        PatientVisitResponse response = patientVisitService.createPatientVisit(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{visitId}")
    public ResponseEntity<PatientVisitResponse> getPatientVisitById(@PathVariable UUID visitId) {
        PatientVisitResponse response = patientVisitService.getPatientVisitById(visitId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PatientVisitResponse>> getPatientVisitsByUserId(@PathVariable UUID userId) {
        List<PatientVisitResponse> response = patientVisitService.getPatientVisitsByUserId(userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{visitId}")
    public ResponseEntity<PatientVisitResponse> updatePatientVisit(
            @PathVariable UUID visitId,
            @Valid @RequestBody UpdatePatientVisitRequest request) {
        PatientVisitResponse response = patientVisitService.updatePatientVisit(visitId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{visitId}")
    public ResponseEntity<Void> deletePatientVisit(@PathVariable UUID visitId) {
        patientVisitService.deletePatientVisit(visitId);
        return ResponseEntity.noContent().build();
    }
}
