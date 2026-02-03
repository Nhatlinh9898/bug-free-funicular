package com.embc.aiblockchain.service.storage;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.stream.Stream;

public interface StorageService {

    /**
     * Initialize the storage location
     */
    void init();

    /**
     * Store a file
     * @param file File to store
     * @param key Unique key for the file
     * @return Path to the stored file
     */
    Path store(MultipartFile file, String key) throws IOException;

    /**
     * Load a file as a resource
     * @param key File key
     * @return Resource containing the file
     */
    Resource loadAsResource(String key);

    /**
     * Delete a file
     * @param key File key
     */
    void delete(String key) throws IOException;

    /**
     * Delete all files in the storage
     */
    void deleteAll();

    /**
     * Load all stored files
     * @return Stream of file paths
     */
    Stream<Path> loadAll() throws IOException;

    /**
     * Calculate file checksum
     * @param file File to calculate checksum for
     * @return Checksum string
     */
    String calculateChecksum(MultipartFile file) throws IOException;

    /**
     * Get file size
     * @param key File key
     * @return File size in bytes
     */
    long getFileSize(String key);

    /**
     * Get file content type
     * @param key File key
     * @return MIME type
     */
    String getContentType(String key);

    /**
     * Check if file exists
     * @param key File key
     * @return true if file exists
     */
    boolean exists(String key);

    /**
     * Get file URL
     * @param key File key
     * @return Public URL of the file
     */
    String getFileUrl(String key);

    /**
     * Copy file to a new location
     * @param sourceKey Source file key
     * @param targetKey Target file key
     */
    void copy(String sourceKey, String targetKey) throws IOException;

    /**
     * Move file to a new location
     * @param sourceKey Source file key
     * @param targetKey Target file key
     */
    void move(String sourceKey, String targetKey) throws IOException;
}
