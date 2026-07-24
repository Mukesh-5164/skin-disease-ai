package com.skinai.mapper;

import com.skinai.dto.imageupload.ImageUploadResponse;
import com.skinai.entity.ImageUpload;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class ImageUploadMapper {

    public ImageUpload toEntity(UUID visitId, UUID userId, String originalImageUrl, String mimeType, Long fileSizeBytes) {
        return ImageUpload.builder()
                .visitId(visitId)
                .userId(userId)
                .originalImageUrl(originalImageUrl)
                .mimeType(mimeType)
                .fileSizeBytes(fileSizeBytes)
                .uploadedAt(LocalDateTime.now())
                .build();
    }

    public ImageUploadResponse toResponse(ImageUpload imageUpload) {
        if (imageUpload == null) {
            return null;
        }
        return ImageUploadResponse.builder()
                .imageUploadId(imageUpload.getImageUploadId())
                .visitId(imageUpload.getVisitId())
                .userId(imageUpload.getUserId())
                .originalImageUrl(imageUpload.getOriginalImageUrl())
                .processedImageUrl(imageUpload.getProcessedImageUrl())
                .mimeType(imageUpload.getMimeType())
                .fileSizeBytes(imageUpload.getFileSizeBytes())
                .uploadedAt(imageUpload.getUploadedAt())
                .createdAt(imageUpload.getCreatedAt())
                .build();
    }
}
