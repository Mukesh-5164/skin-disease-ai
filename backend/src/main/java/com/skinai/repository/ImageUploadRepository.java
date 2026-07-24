package com.skinai.repository;

import com.skinai.entity.ImageUpload;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ImageUploadRepository extends JpaRepository<ImageUpload, UUID> {

    Optional<ImageUpload> findByImageUploadId(UUID imageUploadId);

    Optional<ImageUpload> findByVisitId(UUID visitId);

    List<ImageUpload> findByUserId(UUID userId);
}
