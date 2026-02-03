package com.embc.aiblockchain.service.storage;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.stream.Stream;

@Slf4j
@Service
public class FileSystemStorageService implements StorageService {

    @Value("${app.storage.location:./storage}")
    private String rootLocation;

    private Path rootPath;
    private final Tika tika = new Tika();

    @PostConstruct
    public void init() {
        try {
            rootPath = Paths.get(rootLocation).toAbsolutePath().normalize();
            Files.createDirectories(rootPath);
            log.info("Storage initialized at: {}", rootPath);
        } catch (IOException e) {
            throw new StorageException("Could not initialize storage", e);
        }
    }

    @Override
    public Path store(MultipartFile file, String key) throws IOException {
        try {
            if (file.isEmpty()) {
                throw new StorageException("Failed to store empty file " + file.getOriginalFilename());
            }

            Path destinationFile = rootPath.resolve(key).normalize();
            
            // Ensure the parent directory exists
            Files.createDirectories(destinationFile.getParent());
            
            // Copy file to the target location
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }
            
            return destinationFile;
        } catch (IOException e) {
            throw new StorageException("Failed to store file " + file.getOriginalFilename(), e);
        }
    }

    @Override
    public Resource loadAsResource(String key) {
        try {
            Path file = rootPath.resolve(key);
            Resource resource = new UrlResource(file.toUri());
            
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new StorageFileNotFoundException("Could not read file: " + key);
            }
        } catch (MalformedURLException e) {
            throw new StorageFileNotFoundException("Could not read file: " + key, e);
        }
    }

    @Override
    public void delete(String key) throws IOException {
        Path file = rootPath.resolve(key);
        Files.deleteIfExists(file);
    }

    @Override
    public void deleteAll() {
        FileSystemUtils.deleteRecursively(rootPath.toFile());
    }

    @Override
    public Stream<Path> loadAll() throws IOException {
        try {
            return Files.walk(rootPath, 1)
                .filter(path -> !path.equals(rootPath))
                .map(rootPath::relativize);
        } catch (IOException e) {
            throw new StorageException("Failed to read stored files", e);
        }
    }

    @Override
    public String calculateChecksum(MultipartFile file) throws IOException {
        try (InputStream is = file.getInputStream()) {
            return DigestUtils.md5Hex(is);
        }
    }

    @Override
    public long getFileSize(String key) {
        try {
            Path file = rootPath.resolve(key);
            return Files.size(file);
        } catch (IOException e) {
            throw new StorageException("Could not read file size: " + key, e);
        }
    }

    @Override
    public String getContentType(String key) {
        try {
            Path file = rootPath.resolve(key);
            return tika.detect(file);
        } catch (IOException e) {
            throw new StorageException("Could not determine content type for: " + key, e);
        }
    }

    @Override
    public boolean exists(String key) {
        Path file = rootPath.resolve(key);
        return Files.exists(file) && Files.isRegularFile(file);
    }

    @Override
    public String getFileUrl(String key) {
        // In a real application, this would return a public URL
        // For local filesystem, we return a file:// URL
        return rootPath.resolve(key).toUri().toString();
    }

    @Override
    public void copy(String sourceKey, String targetKey) throws IOException {
        Path source = rootPath.resolve(sourceKey);
        Path target = rootPath.resolve(targetKey);
        
        // Ensure parent directory exists
        Files.createDirectories(target.getParent());
        
        Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
    }

    @Override
    public void move(String sourceKey, String targetKey) throws IOException {
        Path source = rootPath.resolve(sourceKey);
        Path target = rootPath.resolve(targetKey);
        
        // Ensure parent directory exists
        Files.createDirectories(target.getParent());
        
        Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
    }

    public static class StorageException extends RuntimeException {
        public StorageException(String message) {
            super(message);
        }

        public StorageException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public static class StorageFileNotFoundException extends StorageException {
        public StorageFileNotFoundException(String message) {
            super(message);
        }

        public StorageFileNotFoundException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
