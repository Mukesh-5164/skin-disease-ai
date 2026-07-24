package com.skinai.dto.imageupload;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImageUploadResponse {

    private UUID imageUploadId;
    private UUID visitId;
    private UUID userId;
    private String originalImageUrl;
    private String processedImageUrl;
    private String mimeType;
    private Long fileSizeBytes;
    private LocalDateTime uploadedAt;
    private LocalDateTime createdAt;
}
