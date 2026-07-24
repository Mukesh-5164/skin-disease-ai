package com.skinai.dto.patientvisit;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePatientVisitRequest {

    @Size(max = 2000, message = "Notes must not exceed 2000 characters")
    private String notes;
}
