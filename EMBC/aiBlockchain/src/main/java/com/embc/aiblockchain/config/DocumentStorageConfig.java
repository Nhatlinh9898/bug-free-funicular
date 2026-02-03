package com.embc.aiblockchain.config;

import com.embc.aiblockchain.service.storage.StorageService;
import com.embc.aiblockchain.service.storage.impl.FileSystemStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class DocumentStorageConfig {

    @Value("${file.upload-dir:./uploads/documents}")
    private String uploadDir;

    @Bean
    public StorageService documentStorageService() {
        Path rootLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        return new FileSystemStorageService(rootLocation);
    }
}
