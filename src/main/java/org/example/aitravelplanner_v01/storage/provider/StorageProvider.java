package org.example.aitravelplanner_v01.storage.provider;

import java.io.InputStream;

/**
 * Strategy interface for file storage provider implementations.
 */
public interface StorageProvider {

    /**
     * Gets the unique identifier for this storage provider strategy (e.g. "LOCAL", "S3", "CLOUDINARY", "GCS").
     *
     * @return provider strategy name
     */
    String getProviderName();

    /**
     * Stores a file input stream.
     *
     * @param inputStream      content stream
     * @param originalFilename original filename
     * @param contentType      MIME content type
     * @return public or accessible storage URL
     */
    String store(InputStream inputStream, String originalFilename, String contentType);

    /**
     * Deletes a stored file by its URL or identifier.
     *
     * @param fileUrl target file URL or key
     */
    void delete(String fileUrl);
}
