package com.embc.aiblockchain.service;

import com.embc.aiblockchain.exception.FileStorageException;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.util.FileStorageUtils;
import com.embc.aiblockchain.util.FileValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Service for storing and retrieving files.
 */
@Service
public class FileStorageService {

    private final Path fileStorageLocation;
    private final FileValidator fileValidator;
    private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);

    @Autowired
    public FileStorageService(@Value("${file.upload-dir:uploads}") String uploadDir, FileValidator fileValidator) {
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.fileValidator = fileValidator;
    }

    @PostConstruct
    public void init() {
        try {
            FileStorageUtils.createDirectories(this.fileStorageLocation);
            logger.info("File storage location: {}", this.fileStorageLocation);
        } catch (Exception ex) {
            String errorMsg = String.format("Could not create the directory '%s' where the uploaded files will be stored.", 
                this.fileStorageLocation);
            logger.error(errorMsg, ex);
            throw new FileStorageException(errorMsg, ex);
        }
    }

    /**
     * Store a file in the filesystem.
     *
     * @param file The file to store
     * @return The generated filename
     */
    /**
     * Store a file in the filesystem.
     *
     * @param file The file to store
     * @return The generated filename
     */
    /**
     * Store a file in the filesystem.
     *
     * @param file The file to store
     * @return The generated filename
     */
    public String storeFile(MultipartFile file) {
        // Validate file
        fileValidator.validateFile(file);
        fileValidator.validateFileSize(file);

        try {
            // Generate a safe file name
            String originalFileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
            String fileExtension = FileStorageUtils.getFileExtension(originalFileName);
            String newFileName = FileStorageUtils.generateUniqueFileName("file", fileExtension);
            
            // Ensure the upload directory exists
            FileStorageUtils.createDirectories(this.fileStorageLocation);
            
            // Copy file to the target location (Replacing existing file with the same name)
            Path targetLocation = this.fileStorageLocation.resolve(newFileName);
            
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
                logger.info("File '{}' stored successfully as '{}'", originalFileName, newFileName);
                return newFileName;
            }
        } catch (IOException ex) {
            String errorMsg = String.format("Could not store file '%s'", 
                file.getOriginalFilename());
            logger.error(errorMsg, ex);
            throw new FileStorageException(errorMsg, ex);
        }
    }

    /**
     * Load a file as a Resource.
     *
     * @param fileName The name of the file to load
     * @return The Resource object
     */
    public Resource loadFileAsResource(String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists()) {
                return resource;
            } else {
                throw new ResourceNotFoundException("File", "filename", fileName);
            }
        } catch (MalformedURLException ex) {
            throw new ResourceNotFoundException("File", "filename", fileName);
        }
    }

    /**
     * Delete a file from the filesystem.
     *
     * @param fileName The name of the file to delete
     * @return true if the file was deleted, false otherwise
     */
    /**
     * Delete a file from the filesystem.
     *
     * @param fileName The name of the file to delete
     * @return true if the file was deleted, false otherwise
     */
    public boolean deleteFile(String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            if (Files.exists(filePath)) {
                FileStorageUtils.deleteFile(filePath);
                logger.info("File '{}' deleted successfully", fileName);
                return true;
            }
            return false;
        } catch (Exception ex) {
            String errorMsg = String.format("Could not delete file '%s'", fileName);
            logger.error(errorMsg, ex);
            throw new FileStorageException(errorMsg, ex);
        }
    }

    /**
     * Get the content type of a file.
     *
     * @param fileName The name of the file
     * @return The content type of the file
     */
    /**
     * Get the content type of a file.
     *
     * @param fileName The name of the file
     * @return The content type of the file, or "application/octet-stream" if unknown
     */
    public String getContentType(String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            return FileStorageUtils.getContentType(filePath.toString());
        } catch (Exception ex) {
            logger.warn("Could not determine content type for file: {}", fileName, ex);
            return "application/octet-stream";
        }
    }

    /**
     * Get the size of a file.
     *
     * @param fileName The name of the file
     * @return The size of the file in bytes
     */
    public long getFileSize(String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            return Files.size(filePath);
        } catch (IOException ex) {
            throw new FileStorageException("Could not get file size for " + fileName, ex);
        }
    }
    
    /**
     * Check if a file exists.
     *
     * @param fileName The name of the file to check
     * @return true if the file exists, false otherwise
     */
    /**
     * Check if a file exists in the storage.
     *
     * @param fileName The name of the file to check
     * @return true if the file exists and is not a directory, false otherwise
     */
    public boolean fileExists(String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            // Additional security check to prevent directory traversal
            if (!filePath.normalize().startsWith(this.fileStorageLocation.normalize())) {
                throw new FileStorageException("Access denied: Invalid file path");
            }
            return Files.exists(filePath) && !Files.isDirectory(filePath);
        } catch (Exception ex) {
            logger.error("Error checking if file exists: {}", fileName, ex);
            throw new FileStorageException("Could not check if file exists: " + fileName, ex);
        }
    }
    
    /**
     * Get the full path of a file.
     *
     * @param fileName The name of the file
     * @return The full path of the file
     */
    /**
     * Get the full path of a file.
     *
     * @param fileName The name of the file
     * @return The full path of the file
     * @throws FileStorageException if the file path is invalid or access is denied
     */
    public String getFilePath(String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            
            // Security check to prevent directory traversal
            if (!filePath.normalize().startsWith(this.fileStorageLocation.normalize())) {
                throw new FileStorageException("Access denied: Invalid file path");
            }
            
            return filePath.toString();
        } catch (Exception ex) {
            String errorMsg = String.format("Could not get file path for: %s", fileName);
            logger.error(errorMsg, ex);
            throw new FileStorageException(errorMsg, ex);
        }
    }
    
    /**
     * List all files in the storage directory.
     *
     * @return A stream of file names
     */
    /**
     * List all files in the storage directory.
     *
     * @return A stream of file names
     * @throws FileStorageException if the files cannot be listed
     */
    public Stream<String> listAllFiles() {
        try {
            return Files.walk(this.fileStorageLocation, 1)
                .filter(path -> !path.equals(this.fileStorageLocation))
                .filter(Files::isRegularFile)
                .map(this.fileStorageLocation::relativize)
                .map(Path::toString)
                .filter(Objects::nonNull)
                .filter(name -> !name.trim().isEmpty());
        } catch (Exception ex) {
            String errorMsg = "Could not list files in storage";
            logger.error(errorMsg, ex);
            throw new FileStorageException(errorMsg, ex);
        }
    }
    
    /**
     * Create a new directory.
     *
     * @param dirName The name of the directory to create
     * @return The path of the created directory
     */
    public String createDirectory(String dirName) {
        try {
            Path dirPath = this.fileStorageLocation.resolve(dirName).normalize();
            return Files.createDirectories(dirPath).toString();
        } catch (IOException ex) {
            throw new FileStorageException("Could not create directory: " + dirName, ex);
        }
    }
    
    /**
     * Delete a directory and all its contents.
     *
     * @param dirName The name of the directory to delete
     * @return true if the directory was deleted, false otherwise
     */
    public boolean deleteDirectory(String dirName) {
        try {
            Path dirPath = this.fileStorageLocation.resolve(dirName).normalize();
            if (!Files.exists(dirPath)) {
                return false;
            }
            
            // Delete all files and subdirectories first
            Files.walk(dirPath)
                .sorted((a, b) -> b.compareTo(a)) // Sort in reverse order to delete files before directories
                .forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException e) {
                        throw new FileStorageException("Could not delete file: " + path, e);
                    }
                });
                
            return true;
        } catch (IOException ex) {
            throw new FileStorageException("Could not delete directory: " + dirName, ex);
        }
    }
    
    /**
     * Copy a file to a new location.
     *
     * @param sourceFileName The name of the source file
     * @param targetFileName The name of the target file
     * @return The path of the copied file
     */
    public String copyFile(String sourceFileName, String targetFileName) {
        try {
            Path sourcePath = this.fileStorageLocation.resolve(sourceFileName).normalize();
            Path targetPath = this.fileStorageLocation.resolve(targetFileName).normalize();
            
            return Files.copy(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING).toString();
        } catch (IOException ex) {
            throw new FileStorageException("Could not copy file from " + sourceFileName + " to " + targetFileName, ex);
        }
    }
    
    /**
     * Move a file to a new location.
     *
     * @param sourceFileName The name of the source file
     * @param targetFileName The name of the target file
     * @return The path of the moved file
     */
    public String moveFile(String sourceFileName, String targetFileName) {
        try {
            Path sourcePath = this.fileStorageLocation.resolve(sourceFileName).normalize();
            Path targetPath = this.fileStorageLocation.resolve(targetFileName).normalize();
            
            return Files.move(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING).toString();
        } catch (IOException ex) {
            throw new FileStorageException("Could not move file from " + sourceFileName + " to " + targetFileName, ex);
        }
    }
    
    /**
     * Rename a file.
     *
     * @param oldFileName The current name of the file
     * @param newFileName The new name for the file
     * @return The path of the renamed file
     */
    public String renameFile(String oldFileName, String newFileName) {
        return moveFile(oldFileName, newFileName);
    }
}
