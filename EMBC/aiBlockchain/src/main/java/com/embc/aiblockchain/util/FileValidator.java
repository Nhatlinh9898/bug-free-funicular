package com.embc.aiblockchain.util;

import com.embc.aiblockchain.config.properties.FileStorageProperties;
import com.embc.aiblockchain.exception.FileStorageException;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * Utility class for validating file uploads.
 */
@Component
public class FileValidator {

    private final FileStorageProperties fileStorageProperties;

    @Autowired
    public FileValidator(FileStorageProperties fileStorageProperties) {
        this.fileStorageProperties = fileStorageProperties;
    }

    /**
     * Validates the given file.
     *
     * @param file the file to validate
     * @throws FileStorageException if the file is invalid
     */
    public void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FileStorageException("File is empty or null");
        }

        // Check file name
        String fileName = StringUtils.cleanPath(file.getOriginalFilename());
        if (fileName.contains("..")) {
            throw new FileStorageException("Sorry! Filename contains invalid path sequence " + fileName);
        }

        // Check file extension
        String fileExtension = FilenameUtils.getExtension(fileName).toLowerCase(Locale.ROOT);
        if (fileStorageProperties.getAllowedExtensions() != null && 
            !fileStorageProperties.getAllowedExtensions().stream()
                .anyMatch(ext -> ext.trim().toLowerCase(Locale.ROOT).equals("." + fileExtension))) {
            throw new FileStorageException("File type " + fileExtension + " is not allowed. Allowed types are: " + 
                String.join(", ", fileStorageProperties.getAllowedExtensions()));
        }

        // Check MIME type
        if (fileStorageProperties.getAllowedMimeTypes() != null && 
            !fileStorageProperties.getAllowedMimeTypes().contains(file.getContentType())) {
            throw new FileStorageException("File MIME type " + file.getContentType() + " is not allowed");
        }
    }

    /**
     * Validates the size of the given file.
     *
     * @param file the file to validate
     * @throws FileStorageException if the file size exceeds the maximum allowed size
     */
    public void validateFileSize(MultipartFile file) {
        if (file.getSize() > parseSize(fileStorageProperties.getMaxFileSize())) {
            throw new FileStorageException("File size exceeds the maximum allowed size of " + 
                fileStorageProperties.getMaxFileSize());
        }
    }

    /**
     * Parses a size string (e.g., "10MB") to bytes.
     *
     * @param size the size string to parse
     * @return the size in bytes
     */
    private long parseSize(String size) {
        if (size == null || size.isEmpty()) {
            return Long.MAX_VALUE;
        }

        size = size.trim().toUpperCase();
        if (size.endsWith("KB")) {
            return Long.parseLong(size.substring(0, size.length() - 2)) * 1024;
        } else if (size.endsWith("MB")) {
            return Long.parseLong(size.substring(0, size.length() - 2)) * 1024 * 1024;
        } else if (size.endsWith("GB")) {
            return Long.parseLong(size.substring(0, size.length() - 2)) * 1024 * 1024 * 1024;
        } else {
            return Long.parseLong(size);
        }
    }

    /**
     * Gets the file extension from a file name.
     *
     * @param fileName the file name
     * @return the file extension (without the dot), or an empty string if no extension
     * @deprecated Use {@link FileStorageUtils#getFileExtension(String)} instead
     */
    @Deprecated
    public String getFileExtension(String fileName) {
        return FileStorageUtils.getFileExtension(fileName);
    }

    /**
     * Generates a new file name with the given prefix and extension.
     *
     * @param prefix the prefix for the file name
     * @param extension the file extension (with or without the dot)
     * @return the generated file name
     * @deprecated Use {@link FileStorageUtils#generateUniqueFileName(String, String)} instead
     */
    @Deprecated
    public String generateFileName(String prefix, String extension) {
        return FileStorageUtils.generateUniqueFileName(
            prefix, 
            extension != null && extension.startsWith(".") ? 
                extension.substring(1) : extension);
    }
    
    /**
     * Validates that a file has one of the allowed extensions.
     *
     * @param fileName the file name to validate
     * @param allowedExtensions array of allowed extensions (with or without leading dot)
     * @return true if the file has an allowed extension, false otherwise
     */
    public boolean hasAllowedExtension(String fileName, String... allowedExtensions) {
        if (fileName == null || fileName.isEmpty() || allowedExtensions == null || allowedExtensions.length == 0) {
            return false;
        }
        
        String fileExt = FileStorageUtils.getFileExtension(fileName);
        if (fileExt.isEmpty()) {
            return false;
        }
        
        for (String ext : allowedExtensions) {
            if (ext != null && !ext.isEmpty()) {
                // Remove leading dot if present for comparison
                String normalizedExt = ext.startsWith(".") ? ext.substring(1) : ext;
                if (fileExt.equalsIgnoreCase(normalizedExt)) {
                    return true;
                }
            }
        }
        
        return false;
    }
}
