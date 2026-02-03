package com.embc.aiblockchain.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path fileStorageLocation;

    public FileStorageService(@Value("${file.upload-dir:./uploads}") String uploadDir) {
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }

    public String storeFile(MultipartFile file, String subDirectory) throws IOException {
        // Normalize file name
        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
        if (originalFileName.contains("..")) {
            throw new RuntimeException("Sorry! Filename contains invalid path sequence " + originalFileName);
        }

        // Generate a unique file name
        String fileExtension = "";
        int lastDotIndex = originalFileName.lastIndexOf('.');
        if (lastDotIndex > 0) {
            fileExtension = originalFileName.substring(lastDotIndex);
        }
        String fileName = UUID.randomUUID().toString() + fileExtension;

        // Create the target directory if it doesn't exist
        Path targetLocation = this.fileStorageLocation.resolve(subDirectory);
        Files.createDirectories(targetLocation);

        // Copy file to the target location
        Path targetFile = targetLocation.resolve(fileName);
        Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);

        // Return the relative path
        return subDirectory + "/" + fileName;
    }

    public Resource loadFileAsResource(String filePath) throws MalformedURLException {
        Path file = this.fileStorageLocation.resolve(filePath).normalize();
        Resource resource = new UrlResource(file.toUri());
        
        if (resource.exists()) {
            return resource;
        } else {
            throw new RuntimeException("File not found " + filePath);
        }
    }

    public void deleteFile(String filePath) throws IOException {
        Path file = this.fileStorageLocation.resolve(filePath).normalize();
        Files.deleteIfExists(file);
    }
}
