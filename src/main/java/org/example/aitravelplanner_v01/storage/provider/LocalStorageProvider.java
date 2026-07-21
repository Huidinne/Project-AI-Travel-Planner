package org.example.aitravelplanner_v01.storage.provider;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.aitravelplanner_v01.storage.config.StorageProperties;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Local filesystem implementation of {@link StorageProvider}.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class LocalStorageProvider implements StorageProvider {

    private final StorageProperties storageProperties;

    @Override
    public String getProviderName() {
        return "LOCAL";
    }

    @Override
    public String store(InputStream inputStream, String originalFilename, String contentType) {
        try {
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String storedFilename = UUID.randomUUID().toString() + extension;
            Path uploadPath = Paths.get(storageProperties.getLocalUploadDir());

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Path targetPath = uploadPath.resolve(storedFilename);
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);

            String url = storageProperties.getLocalBaseUrl() + storedFilename;
            log.info("File stored successfully on local filesystem at {}", targetPath);
            return url;
        } catch (Exception e) {
            log.error("Failed to store file on local filesystem: {}", e.getMessage(), e);
            throw new IllegalStateException("Failed to store file on local filesystem: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String fileUrl) {
        if (fileUrl == null || fileUrl.isBlank()) return;
        try {
            String filename = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
            Path filePath = Paths.get(storageProperties.getLocalUploadDir()).resolve(filename);
            Files.deleteIfExists(filePath);
            log.info("File deleted successfully from local filesystem at {}", filePath);
        } catch (Exception e) {
            log.error("Failed to delete local file {}: {}", fileUrl, e.getMessage(), e);
        }
    }
}
