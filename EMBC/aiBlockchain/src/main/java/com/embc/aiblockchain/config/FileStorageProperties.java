package com.embc.aiblockchain.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for file storage.
 * Maps to the 'file' prefix in application.properties/yml.
 */
@ConfigurationProperties(prefix = "file")
public class FileStorageProperties {
    private String uploadDir;

    public String getUploadDir() {
        return uploadDir;
    }

    public void setUploadDir(String uploadDir) {
        this.uploadDir = uploadDir;
    }
}
