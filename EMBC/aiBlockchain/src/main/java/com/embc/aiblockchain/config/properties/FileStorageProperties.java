package com.embc.aiblockchain.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * Configuration properties for file storage.
 */
@Component
@ConfigurationProperties(prefix = "file")
public class FileStorageProperties {
    private String uploadDir;
    private String maxFileSize;
    private String maxRequestSize;
    private List<String> allowedExtensions;
    private List<String> allowedMimeTypes;

    public String getUploadDir() {
        return uploadDir;
    }

    public void setUploadDir(String uploadDir) {
        this.uploadDir = uploadDir;
    }

    public String getMaxFileSize() {
        return maxFileSize;
    }

    public void setMaxFileSize(String maxFileSize) {
        this.maxFileSize = maxFileSize;
    }

    public String getMaxRequestSize() {
        return maxRequestSize;
    }

    public void setMaxRequestSize(String maxRequestSize) {
        this.maxRequestSize = maxRequestSize;
    }

    public List<String> getAllowedExtensions() {
        return allowedExtensions;
    }

    public void setAllowedExtensions(List<String> allowedExtensions) {
        this.allowedExtensions = allowedExtensions;
    }
    
    public void setAllowedExtensions(String allowedExtensions) {
        this.allowedExtensions = Arrays.asList(allowedExtensions.split(","));
    }

    public List<String> getAllowedMimeTypes() {
        return allowedMimeTypes;
    }

    public void setAllowedMimeTypes(List<String> allowedMimeTypes) {
        this.allowedMimeTypes = allowedMimeTypes;
    }
    
    public void setAllowedMimeTypes(String allowedMimeTypes) {
        this.allowedMimeTypes = Arrays.asList(allowedMimeTypes.split(","));
    }

    @Override
    public String toString() {
        return "FileStorageProperties{" +
                "uploadDir='" + uploadDir + '\'' +
                ", maxFileSize='" + maxFileSize + '\'' +
                ", maxRequestSize='" + maxRequestSize + '\'' +
                ", allowedExtensions=" + allowedExtensions +
                ", allowedMimeTypes=" + allowedMimeTypes +
                '}';
    }
}
