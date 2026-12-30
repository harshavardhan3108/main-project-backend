package com.app.template.service;

import com.app.template.entity.MenuImageEntity;
import com.app.template.exception.AppException;
import com.app.template.exception.ResourceNotFoundException;
import com.app.template.repository.MenuImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ImageStorageService {

    private static final long MAX_BYTES = 5L * 1024L * 1024L; // 5 MB
    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/webp",
            "image/gif"
    );

    private final MenuImageRepository imageRepository;

    @Transactional
    public MenuImageEntity store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new AppException("Please select an image file to upload.");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new AppException("Image must be 5 MB or smaller.");
        }

        String contentType = file.getContentType() == null
                ? ""
                : file.getContentType().trim().toLowerCase();
        if (!ALLOWED_TYPES.contains(contentType)) {
            throw new AppException("Only JPEG, PNG, WebP, or GIF images are allowed.");
        }
        if ("image/jpg".equals(contentType)) {
            contentType = "image/jpeg";
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new AppException("Failed to read uploaded image file.");
        }

        String filename = file.getOriginalFilename();
        if (filename != null && filename.length() > 250) {
            filename = filename.substring(filename.length() - 250);
        }

        return imageRepository.save(MenuImageEntity.builder()
                .originalFilename(filename)
                .contentType(contentType)
                .sizeBytes(bytes.length)
                .data(bytes)
                .build());
    }

    @Transactional(readOnly = true)
    public MenuImageEntity getById(Long id) {
        return imageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Image not found."));
    }
}
