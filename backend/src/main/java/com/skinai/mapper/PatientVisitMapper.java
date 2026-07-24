package com.skinai.mapper;

import com.skinai.dto.patientvisit.CreatePatientVisitRequest;
import com.skinai.dto.patientvisit.PatientVisitResponse;
import com.skinai.dto.patientvisit.UpdatePatientVisitRequest;
import com.skinai.entity.PatientVisit;
import com.skinai.entity.User;
import com.skinai.entity.enums.VisitStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class PatientVisitMapper {

    public PatientVisit toEntity(CreatePatientVisitRequest request, User user) {
        if (request == null) {
            return null;
        }
        return PatientVisit.builder()
                .userId(user != null ? user.getUserId() : null)
                .notes(request.getNotes())
                .visitDate(LocalDateTime.now())
                .status(VisitStatus.PENDING)
                .build();
    }

    public PatientVisit toEntity(CreatePatientVisitRequest request, UUID userId) {
        if (request == null) {
            return null;
        }
        return PatientVisit.builder()
                .userId(userId)
                .notes(request.getNotes())
                .visitDate(LocalDateTime.now())
                .status(VisitStatus.PENDING)
                .build();
    }

    public PatientVisitResponse toResponse(PatientVisit patientVisit) {
        if (patientVisit == null) {
            return null;
        }
        return PatientVisitResponse.builder()
                .visitId(patientVisit.getVisitId())
                .userId(patientVisit.getUserId())
                .visitDate(patientVisit.getVisitDate())
                .status(patientVisit.getStatus())
                .notes(patientVisit.getNotes())
                .createdAt(patientVisit.getCreatedAt())
                .updatedAt(patientVisit.getUpdatedAt())
                .build();
    }

    public void updateEntity(UpdatePatientVisitRequest request, PatientVisit patientVisit) {
        if (request == null || patientVisit == null) {
            return;
        }
        if (request.getStatus() != null) {
            patientVisit.setStatus(request.getStatus());
        }
        if (request.getNotes() != null) {
            patientVisit.setNotes(request.getNotes());
        }
    }
}
