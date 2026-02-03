package com.embc.aiblockchain.util;

import com.embc.aiblockchain.exception.FileStorageException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Utility class for file storage operations.
 */
public class FileStorageUtils {

    private FileStorageUtils() {
        // Private constructor to prevent instantiation
    }

    /**
     * Get file extension from file name.
     *
     * @param fileName the file name
     * @return the file extension or empty string if no extension found
     */
    public static String getFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        int lastDotIndex = fileName.lastIndexOf('.');
        return lastDotIndex > 0 ? fileName.substring(lastDotIndex + 1).toLowerCase() : "";
    }

    /**
     * Generate a unique file name with the given prefix and extension.
     *
     * @param prefix    the file name prefix
     * @param extension the file extension (without dot)
     * @return a unique file name
     */
    public static String generateUniqueFileName(String prefix, String extension) {
        String uniqueId = UUID.randomUUID().toString().replace("-", "");
        return String.format("%s_%s.%s", 
            prefix, 
            uniqueId, 
            extension != null ? extension : "");
    }

    /**
     * Sanitize file name to remove any path traversal sequences and invalid characters.
     *
     * @param fileName the original file name
     * @return sanitized file name
     */
    public static String sanitizeFileName(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            throw new FileStorageException("File name cannot be empty");
        }

        // Remove path traversal sequences
        String sanitized = fileName.replaceAll("(\\.\\.|/|\\\\|:)", "_");
        
        // Remove other potentially dangerous characters
        sanitized = sanitized.replaceAll("[\\x00-\\x1F\\x7F\\\"<>|?*]+", "_");
        
        // Remove leading/trailing dots and spaces
        sanitized = sanitized.replaceAll("^[.\\s]+|[.\\s]+$", "");
        
        if (sanitized.isEmpty()) {
            throw new FileStorageException("File name contains only invalid characters: " + fileName);
        }
        
        return sanitized;
    }

    /**
     * Create directories if they don't exist.
     *
     * @param directoryPath the directory path to create
     * @throws FileStorageException if directories cannot be created
     */
    public static void createDirectories(Path directoryPath) throws FileStorageException {
        try {
            if (!Files.exists(directoryPath)) {
                Files.createDirectories(directoryPath);
            }
        } catch (IOException e) {
            throw new FileStorageException("Could not create the directory: " + directoryPath, e);
        }
    }

    /**
     * Delete a file if it exists.
     *
     * @param filePath the file to delete
     * @throws FileStorageException if the file cannot be deleted
     */
    public static void deleteFile(Path filePath) throws FileStorageException {
        try {
            if (Files.exists(filePath)) {
                Files.delete(filePath);
            }
        } catch (IOException e) {
            throw new FileStorageException("Could not delete file: " + filePath, e);
        }
    }

    /**
     * Validate a file based on size, extension, and content type.
     *
     * @param file           the file to validate
     * @param maxFileSize    the maximum allowed file size in bytes
     * @param allowedExtensions comma-separated list of allowed file extensions (e.g., ".txt,.pdf")
     * @param allowedMimeTypes comma-separated list of allowed MIME types (e.g., "text/plain,application/pdf")
     * @throws FileStorageException if the file is not valid
     */
    public static void validateFile(MultipartFile file, long maxFileSize, 
                                   String allowedExtensions, String allowedMimeTypes) {
        if (file == null || file.isEmpty()) {
            throw new FileStorageException("File is empty");
        }

        // Check file size
        if (file.getSize() > maxFileSize) {
            throw new FileStorageException("File size exceeds the maximum allowed size of " + 
                maxFileSize + " bytes");
        }

        String originalFileName = file.getOriginalFilename();
        if (originalFileName == null || originalFileName.isEmpty()) {
            throw new FileStorageException("File name cannot be empty");
        }

        // Check file extension
        String fileExtension = getFileExtension(originalFileName);
        if (allowedExtensions != null && !allowedExtensions.isEmpty()) {
            String[] extensions = allowedExtensions.toLowerCase().split(",");
            boolean validExtension = false;
            for (String ext : extensions) {
                if (ext.trim().equalsIgnoreCase("." + fileExtension)) {
                    validExtension = true;
                    break;
                }
            }
            if (!validExtension) {
                throw new FileStorageException("File type not allowed. Allowed types: " + allowedExtensions);
            }
        }

        // Check content type
        String fileContentType = file.getContentType();
        if (allowedMimeTypes != null && !allowedMimeTypes.isEmpty() && fileContentType != null) {
            String[] mimeTypes = allowedMimeTypes.toLowerCase().split(",");
            boolean validMimeType = false;
            for (String mimeType : mimeTypes) {
                if (mimeType.trim().equalsIgnoreCase(fileContentType)) {
                    validMimeType = true;
                    break;
                }
            }
            if (!validMimeType) {
                throw new FileStorageException("File content type not allowed. Allowed types: " + allowedMimeTypes);
            }
        }
    }

    /**
     * Get the content type of a file based on its extension.
     *
     * @param fileName the file name
     * @return the MIME type of the file
     */
    public static String getContentType(String fileName) {
        try {
            Path path = Paths.get(fileName);
            return Files.probeContentType(path);
        } catch (IOException e) {
            return "application/octet-stream";
        }
    }

    /**
     * Get the file name without extension.
     *
     * @param fileName the file name
     * @return the file name without extension
     */
    public static String getFileNameWithoutExtension(String fileName) {
        if (fileName == null) {
            return "";
        }
        int lastDotIndex = fileName.lastIndexOf('.');
        return lastDotIndex > 0 ? fileName.substring(0, lastDotIndex) : fileName;
    }
}
