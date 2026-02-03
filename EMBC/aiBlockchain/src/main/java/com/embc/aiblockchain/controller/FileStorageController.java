package com.embc.aiblockchain.controller;

import com.embc.aiblockchain.exception.FileStorageException;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.service.FileStorageService;
import com.embc.aiblockchain.util.FileStorageUtils;
import io.swagger.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * REST controller for managing file uploads and downloads.
 */
@RestController
@RequestMapping("/api/files")
@Api(tags = "File Storage", description = "APIs for managing file uploads and downloads")
public class FileStorageController {

    private final FileStorageService fileStorageService;

    @Autowired
    public FileStorageController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    /**
     * Upload a file.
     *
     * @param file The file to upload
     * @return The file download URI
     */
    /**
     * Upload a file to the server.
     *
     * @param file The file to upload
     * @return Response containing file details if successful, or error message if failed
     */
    @PostMapping("/upload")
    @ApiOperation(value = "Upload a file", response = FileUploadResponse.class)
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "File uploaded successfully"),
        @ApiResponse(code = 400, message = "Invalid file format, size, or validation failed"),
        @ApiResponse(code = 401, message = "Not authenticated"),
        @ApiResponse(code = 403, message = "Not authorized"),
        @ApiResponse(code = 413, message = "File too large"),
        @ApiResponse(code = 500, message = "Internal server error")
    })
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> uploadFile(
            @ApiParam(value = "File to upload", required = true)
            @RequestParam("file") @Valid @NotNull(message = "File is required") MultipartFile file) {
        
        String originalFilename = file.getOriginalFilename();
        logger.info("Received file upload request for: {}", originalFilename);
        
        try {
            // Store the file and get the generated file name
            String storedFileName = fileStorageService.storeFile(file);
            
            // Build the file download URL
            String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/files/download/")
                .path(storedFileName)
                .toUriString();
            
            // Create and return the response
            FileUploadResponse response = new FileUploadResponse(
                storedFileName,
                fileDownloadUri,
                file.getContentType(),
                file.getSize()
            );
            
            logger.info("File '{}' uploaded successfully as '{}'", originalFilename, storedFileName);
            return ResponseEntity.ok(response);
            
        } catch (FileStorageException ex) {
            logger.error("File storage error for '{}': {}", originalFilename, ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));
                
        } catch (Exception ex) {
            logger.error("Unexpected error during file upload of '{}'", originalFilename, ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Could not upload the file: " + originalFilename));
        }
    }

    /**
     * Download a file.
     *
     * @param fileName The name of the file to download
     * @return The file as a resource
     */
    /**
     * Download a file from the server.
     *
     * @param fileName The name of the file to download
     * @param request The HTTP request
     * @return The file as a resource for download
     */
    @GetMapping("/download/{fileName:.+}")
    @ApiOperation(value = "Download a file")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "File downloaded successfully"),
        @ApiResponse(code = 400, message = "Invalid file name"),
        @ApiResponse(code = 404, message = "File not found"),
        @ApiResponse(code = 500, message = "Internal server error")
    })
    public ResponseEntity<?> downloadFile(
            @ApiParam(value = "Name of the file to download", required = true)
            @PathVariable @NotBlank(message = "File name is required") String fileName,
            HttpServletRequest request) {
                
        logger.info("Received download request for file: {}", fileName);
        
        try {
            // Security check: Prevent directory traversal
            if (fileName.contains("..")) {
                logger.warn("Potential directory traversal attempt detected: {}", fileName);
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid file name"));
            }
            
            // Check if file exists
            if (!fileStorageService.fileExists(fileName)) {
                logger.warn("File not found: {}", fileName);
                return ResponseEntity.notFound().build();
            }
            
            // Load the file as a resource
            Resource resource = fileStorageService.loadFileAsResource(fileName);
            
            // Try to determine file's content type
            String contentType = null;
            try {
                contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
            } catch (IOException ex) {
                logger.debug("Could not determine file type for: {}", fileName, ex);
            }
            
            // Fallback to the default content type if type could not be determined
            if (contentType == null) {
                contentType = "application/octet-stream";
            }
            
            logger.info("Serving file '{}' with content type: {}", fileName, contentType);
            
            return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                    String.format("attachment; filename=\"%s\"", resource.getFilename()))
                .body(resource);
                
        } catch (ResourceNotFoundException ex) {
            logger.warn("File not found: {}", fileName);
            return ResponseEntity.notFound().build();
            
        } catch (Exception ex) {
            logger.error("Error downloading file: {}", fileName, ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Could not download the file: " + fileName));
        }
    }

    /**
     * Get all files info.
     *
     * @return List of file info
     */
    /**
     * Get a list of all uploaded files with their metadata.
     *
     * @return List of file information
     */
    @GetMapping("/list")
    @ApiOperation(value = "List all uploaded files", response = List.class)
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Successfully retrieved list of files"),
        @ApiResponse(code = 401, message = "Not authenticated"),
        @ApiResponse(code = 403, message = "Not authorized"),
        @ApiResponse(code = 500, message = "Internal server error")
    })
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> listFiles() {
        logger.info("Received request to list all files");
        
        try {
            // Get list of files and convert to FileInfo objects
            List<FileInfo> files = fileStorageService.listAllFiles()
                .filter(fileName -> {
                    // Filter out any invalid file names
                    if (fileName == null || fileName.trim().isEmpty()) {
                        return false;
                    }
                    // Additional security check
                    return !fileName.contains("..") && !fileName.startsWith("/");
                })
                .map(fileName -> {
                    try {
                        // Build download URL
                        String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
                            .path("/api/files/download/")
                            .path(fileName)
                            .toUriString();
                        
                        // Get file metadata
                        long fileSize = fileStorageService.getFileSize(fileName);
                        String contentType = fileStorageService.getContentType(fileName);
                        
                        return new FileInfo(
                            fileName,
                            fileDownloadUri,
                            contentType,
                            fileSize
                        );
                    } catch (Exception e) {
                        logger.warn("Error processing file info for: {}", fileName, e);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
                
            logger.info("Returning list of {} files", files.size());
            return ResponseEntity.ok(files);
            
        } catch (Exception ex) {
            logger.error("Error listing files", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Error listing files: " + ex.getMessage()));
        }
    }

    /**
     * Delete a file.
     *
     * @param fileName The name of the file to delete
     * @return Response with status
     */
    /**
     * Delete a file from the server.
     *
     * @param fileName The name of the file to delete
     * @return Empty response with status 204 if successful, or error message
     */
    @DeleteMapping("/{fileName}")
    @ApiOperation(value = "Delete a file")
    @ApiResponses(value = {
        @ApiResponse(code = 204, message = "File deleted successfully"),
        @ApiResponse(code = 400, message = "Invalid file name"),
        @ApiResponse(code = 401, message = "Not authenticated"),
        @ApiResponse(code = 403, message = "Not authorized"),
        @ApiResponse(code = 404, message = "File not found"),
        @ApiResponse(code = 500, message = "Internal server error")
    })
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteFile(
            @ApiParam(value = "Name of the file to delete", required = true)
            @PathVariable @NotBlank(message = "File name is required") String fileName) {
                
        logger.info("Received request to delete file: {}", fileName);
        
        try {
            // Security check: Prevent directory traversal
            if (fileName.contains("..") || fileName.startsWith("/")) {
                logger.warn("Potential directory traversal attempt detected: {}", fileName);
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid file name"));
            }
            
            // Check if file exists
            if (!fileStorageService.fileExists(fileName)) {
                logger.warn("File not found for deletion: {}", fileName);
                return ResponseEntity.notFound().build();
            }
            
            // Attempt to delete the file
            boolean deleted = fileStorageService.deleteFile(fileName);
            if (deleted) {
                logger.info("File deleted successfully: {}", fileName);
                return ResponseEntity.noContent().build();
            } else {
                logger.error("Failed to delete file: {}", fileName);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Could not delete file: " + fileName));
            }
            
        } catch (Exception ex) {
            logger.error("Error deleting file: {}", fileName, ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Could not delete file: " + ex.getMessage()));
        }
    }

    /**
     * Response object for file uploads.
     */
    @ApiModel(description = "File upload response")
    public static class FileUploadResponse {
        @ApiModelProperty(notes = "The name of the stored file")
        private String fileName;

        @ApiModelProperty(notes = "The download URL for the file")
        private String fileDownloadUri;

        @ApiModelProperty(notes = "The MIME type of the file")
        private String fileType;

        @ApiModelProperty(notes = "The size of the file in bytes")
        private long size;

        public FileUploadResponse() {
            // Default constructor for JSON deserialization
        }

        public FileUploadResponse(String fileName, String fileDownloadUri, String fileType, long size) {
            this.fileName = fileName;
            this.fileDownloadUri = fileDownloadUri;
            this.fileType = fileType;
            this.size = size;
        }

        // Getters and setters
        public String getFileName() {
            return fileName;
        }

        public void setFileName(String fileName) {
            this.fileName = fileName;
        }

        public String getFileDownloadUri() {
            return fileDownloadUri;
        }

        public void setFileDownloadUri(String fileDownloadUri) {
            this.fileDownloadUri = fileDownloadUri;
        }

        public String getFileType() {
            return fileType;
        }

        public void setFileType(String fileType) {
            this.fileType = fileType;
        }

        public long getSize() {
            return size;
        }

        public void setSize(long size) {
            this.size = size;
        }

        @Override
        public String toString() {
            return "FileUploadResponse{" +
                "fileName='" + fileName + '\'' +
                ", fileDownloadUri='" + fileDownloadUri + '\'' +
                ", fileType='" + fileType + '\'' +
                ", size=" + size +
                '}';
        }
    }

    /**
     * File information object.
     */
    @ApiModel(description = "File information")
    public static class FileInfo {
        @ApiModelProperty(notes = "The name of the file")
        private String name;

        @ApiModelProperty(notes = "The URL to download the file")
        private String url;

        @ApiModelProperty(notes = "The MIME type of the file")
        private String type;

        @ApiModelProperty(notes = "The size of the file in bytes")
        private long size;

        @ApiModelProperty(notes = "The last modified timestamp")
        private long lastModified;

        public FileInfo() {
            // Default constructor for JSON deserialization
        }

        public FileInfo(String name, String url, String type, long size) {
            this.name = name;
            this.url = url;
            this.type = type;
            this.size = size;
            this.lastModified = System.currentTimeMillis();
        }

        // Getters and setters
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public long getSize() {
            return size;
        }

        public void setSize(long size) {
            this.size = size;
        }

        public long getLastModified() {
            return lastModified;
        }

        public void setLastModified(long lastModified) {
            this.lastModified = lastModified;
        }

        @Override
        public String toString() {
            return "FileInfo{" +
                "name='" + name + '\'' +
                ", url='" + url + '\'' +
                ", type='" + type + '\'' +
                ", size=" + size +
                ", lastModified=" + lastModified +
                '}';
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            FileInfo fileInfo = (FileInfo) o;
            return size == fileInfo.size &&
                lastModified == fileInfo.lastModified &&
                Objects.equals(name, fileInfo.name) &&
                Objects.equals(url, fileInfo.url) &&
                Objects.equals(type, fileInfo.type);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, url, type, size, lastModified);
        }
    }
}
