package org.example.aitravelplanner_v01.storage.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties class mapping app.storage settings from application.properties,
 * including placeholders for future AWS S3, Cloudinary, and Google Cloud Storage providers.
 */
@Configuration
@ConfigurationProperties(prefix = "app.storage")
@Getter
@Setter
public class StorageProperties {

    /**
     * Active storage provider strategy name ("LOCAL", "S3", "CLOUDINARY", "GCS").
     */
    private String activeProvider = "LOCAL";

    private String localUploadDir = "uploads";
    private String localBaseUrl = "/uploads/";

    /**
     * Configuration placeholder for future AWS S3 integration.
     */
    private S3 s3 = new S3();

    /**
     * Configuration placeholder for future Cloudinary integration.
     */
    private Cloudinary cloudinary = new Cloudinary();

    /**
     * Configuration placeholder for future Google Cloud Storage integration.
     */
    private Gcs gcs = new Gcs();

    @Getter
    @Setter
    public static class S3 {
        private String bucketName;
        private String region;
        private String accessKey;
        private String secretKey;
    }

    @Getter
    @Setter
    public static class Cloudinary {
        private String cloudName;
        private String apiKey;
        private String apiSecret;
    }

    @Getter
    @Setter
    public static class Gcs {
        private String bucketName;
        private String projectId;
        private String credentialsPath;
    }
}
