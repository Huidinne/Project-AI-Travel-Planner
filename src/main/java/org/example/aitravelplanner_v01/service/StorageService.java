package org.example.aitravelplanner_v01.service;

import java.io.InputStream;

/**
 * High-level business service interface for storing and deleting files using the active storage strategy.
 */
public interface StorageService {

    /**
     * Stores a file using the configured active storage provider.
     *
     * @param inputStream      file content stream
     * @param originalFilename original file name
     * @param contentType      MIME content type
     * @return accessible file URL or path
     */
    String storeFile(InputStream inputStream, String originalFilename, String contentType);

    /**
     * Helper convenience method to store a Spring MultipartFile.
     *
     * @param file the uploaded file
     * @return accessible file URL or path
     */
    default String store(org.springframework.web.multipart.MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Cannot store empty or null file");
        }
        try {
            return storeFile(file.getInputStream(), file.getOriginalFilename(), file.getContentType());
        } catch (Exception e) {
            throw new IllegalStateException("Failed to read multipart file stream: " + e.getMessage(), e);
        }
    }

    /**
     * Deletes a stored file using the configured active storage provider.
     *
     * @param fileUrl target file URL or identifier
     */
    void deleteFile(String fileUrl);

    /**
     * Alias method for deleting a stored file.
     *
     * @param fileUrl target file URL or identifier
     */
    default void delete(String fileUrl) {
        deleteFile(fileUrl);
    }
}
