package com.embc.aiblockchain.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.unit.DataSize;

@Configuration
public class StorageConfig {

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    @Value("${file.max-file-size:10MB}")
    private DataSize maxFileSize;

    @Value("${file.max-request-size:10MB}")
    private DataSize maxRequestSize;

    @Value("${file.allowed-extensions:.pdf,.doc,.docx,.xls,.xlsx,.jpg,.jpeg,.png,.gif}")
    private String[] allowedExtensions;

    @Value("${file.allowed-mime-types:}")
    private String[] allowedMimeTypes;

    @Bean
    public StorageProperties storageProperties() {
        return new StorageProperties(
                uploadDir,
                maxFileSize.toBytes(),
                maxRequestSize.toBytes(),
                allowedExtensions,
                allowedMimeTypes
        );
    }

    public record StorageProperties(
            String uploadDir,
            long maxFileSize,
            long maxRequestSize,
            String[] allowedExtensions,
            String[] allowedMimeTypes
    ) {}
}
