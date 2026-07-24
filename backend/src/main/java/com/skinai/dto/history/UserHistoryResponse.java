package com.skinai.dto.history;

import com.skinai.dto.imageupload.ImageUploadResponse;
import com.skinai.dto.patientvisit.PatientVisitResponse;
import com.skinai.dto.prediction.PredictionResponse;
import com.skinai.dto.recommendation.RecommendationResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserHistoryResponse {

    private UUID userId;
    private List<PatientVisitResponse> visits;
    private List<ImageUploadResponse> imageUploads;
    private List<PredictionResponse> predictions;
    private List<RecommendationResponse> recommendations;
}
