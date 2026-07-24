package com.skinai.service;

import com.skinai.dto.imageupload.ImageUploadResponse;
import com.skinai.entity.ImageUpload;
import com.skinai.exception.ResourceNotFoundException;
import com.skinai.mapper.ImageUploadMapper;
import com.skinai.repository.ImageUploadRepository;
import com.skinai.repository.PatientVisitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ImageUploadService {

    private final ImageUploadRepository imageUploadRepository;
    private final PatientVisitRepository patientVisitRepository;
    private final ImageUploadMapper imageUploadMapper;

    @Transactional
    public ImageUploadResponse uploadImage(UUID visitId, UUID userId, MultipartFile file) {
        if (!patientVisitRepository.existsByVisitId(visitId)) {
            throw new ResourceNotFoundException("Patient visit not found with ID: " + visitId);
        }

        // Mock Supabase Storage URL generation (Ready for Supabase Storage SDK integration)
        String simulatedStorageUrl = "https://supabase.co/storage/v1/object/public/skin-images/" 
                + visitId + "_" + file.getOriginalFilename();

        ImageUpload imageUpload = imageUploadMapper.toEntity(
                visitId,
                userId,
                simulatedStorageUrl,
                file.getContentType() != null ? file.getContentType() : "image/jpeg",
                file.getSize()
        );

        ImageUpload savedUpload = imageUploadRepository.save(imageUpload);
        return imageUploadMapper.toResponse(savedUpload);
    }

    @Transactional(readOnly = true)
    public ImageUploadResponse getImageUploadById(UUID imageUploadId) {
        ImageUpload imageUpload = imageUploadRepository.findByImageUploadId(imageUploadId)
                .orElseThrow(() -> new ResourceNotFoundException("Image upload not found with ID: " + imageUploadId));
        return imageUploadMapper.toResponse(imageUpload);
    }

    @Transactional(readOnly = true)
    public ImageUploadResponse getImageUploadByVisitId(UUID visitId) {
        ImageUpload imageUpload = imageUploadRepository.findByVisitId(visitId)
                .orElseThrow(() -> new ResourceNotFoundException("Image upload not found for visit ID: " + visitId));
        return imageUploadMapper.toResponse(imageUpload);
    }
}
