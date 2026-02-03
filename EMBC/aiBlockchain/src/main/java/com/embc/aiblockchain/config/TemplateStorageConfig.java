package com.embc.aiblockchain.config;

import com.embc.aiblockchain.service.storage.StorageService;
import com.embc.aiblockchain.service.storage.impl.FileSystemStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class TemplateStorageConfig {

    @Value("${file.template-dir:./templates}")
    private String templateDir;

    @Bean
    @Primary
    public StorageService templateStorageService() {
        Path rootLocation = Paths.get(templateDir).toAbsolutePath().normalize();
        return new FileSystemStorageService(rootLocation);
    }
}
