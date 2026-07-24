package com.skinai.controller;

import com.skinai.dto.imageupload.ImageUploadResponse;
import com.skinai.service.ImageUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/image-uploads")
@RequiredArgsConstructor
public class ImageUploadController {

    private final ImageUploadService imageUploadService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImageUploadResponse> uploadImage(
            @RequestParam("visitId") UUID visitId,
            @RequestParam("userId") UUID userId,
            @RequestParam("file") MultipartFile file) {
        ImageUploadResponse response = imageUploadService.uploadImage(visitId, userId, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{imageUploadId}")
    public ResponseEntity<ImageUploadResponse> getImageUploadById(@PathVariable UUID imageUploadId) {
        ImageUploadResponse response = imageUploadService.getImageUploadById(imageUploadId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/visit/{visitId}")
    public ResponseEntity<ImageUploadResponse> getImageUploadByVisitId(@PathVariable UUID visitId) {
        ImageUploadResponse response = imageUploadService.getImageUploadByVisitId(visitId);
        return ResponseEntity.ok(response);
    }
}
