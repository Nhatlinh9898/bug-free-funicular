package com.embc.aiblockchain.util;

import com.embc.aiblockchain.exception.FileStorageException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

class FileStorageUtilsTest {

    @TempDir
    Path tempDir;

    @Test
    void getFileExtension_ShouldReturnCorrectExtension() {
        assertEquals("txt", FileStorageUtils.getFileExtension("test.txt"));
        assertEquals("jpg", FileStorageUtils.getFileExtension("image.test.jpg"));
        assertEquals("", FileStorageUtils.getFileExtension("no_extension"));
        assertEquals("", FileStorageUtils.getFileExtension(""));
        assertEquals("", FileStorageUtils.getFileExtension(null));
    }

    @Test
    void generateUniqueFileName_ShouldGenerateUniqueName() {
        String fileName1 = FileStorageUtils.generateUniqueFileName("test", "txt");
        String fileName2 = FileStorageUtils.generateUniqueFileName("test", "txt");
        
        assertNotNull(fileName1);
        assertNotNull(fileName2);
        assertNotEquals(fileName1, fileName2);
        assertTrue(fileName1.startsWith("test_"));
        assertTrue(fileName1.endsWith(".txt"));
    }

    @Test
    void sanitizeFileName_ShouldRemoveInvalidCharacters() {
        String sanitized = FileStorageUtils.sanitizeFileName("../../malicious/../file.txt");
        assertEquals("malicious..file.txt", sanitized);
        
        sanitized = FileStorageUtils.sanitizeFileName("file with spaces.txt");
        assertEquals("file_with_spaces.txt", sanitized);
        
        sanitized = FileStorageUtils.sanitizeFileName("file!@#$%^&*()_+{}|:"<>?-=[];',.txt");
        assertEquals("file_@_%^&_()_+{}____-__;_,.txt", sanitized);
    }

    @Test
    void createDirectories_ShouldCreateDirectoryIfNotExists() throws IOException {
        Path testDir = tempDir.resolve("test-dir");
        assertFalse(Files.exists(testDir));
        
        FileStorageUtils.createDirectories(testDir);
        
        assertTrue(Files.exists(testDir));
        assertTrue(Files.isDirectory(testDir));
    }

    @Test
    void createDirectories_ShouldNotFailIfDirectoryExists() throws IOException {
        Path testDir = tempDir.resolve("existing-dir");
        Files.createDirectories(testDir);
        
        // Should not throw exception
        FileStorageUtils.createDirectories(testDir);
        
        assertTrue(Files.exists(testDir));
    }

    @Test
    void deleteFile_ShouldDeleteFileIfExists() throws IOException {
        Path testFile = tempDir.resolve("test-file.txt");
        Files.createFile(testFile);
        
        assertTrue(Files.exists(testFile));
        
        FileStorageUtils.deleteFile(testFile);
        
        assertFalse(Files.exists(testFile));
    }

    @Test
    void deleteFile_ShouldNotFailIfFileDoesNotExist() {
        Path nonExistentFile = tempDir.resolve("non-existent-file.txt");
        
        // Should not throw exception
        FileStorageUtils.deleteFile(nonExistentFile);
    }

    @Test
    void validateFile_ShouldThrowExceptionForNullFile() {
        assertThrows(FileStorageException.class, 
            () -> FileStorageUtils.validateFile(null, 1024, ".txt", "text/plain"));
    }

    @Test
    void validateFile_ShouldThrowExceptionForEmptyFile() {
        MockMultipartFile emptyFile = new MockMultipartFile(
            "file", "empty.txt", "text/plain", new byte[0]);
            
        assertThrows(FileStorageException.class,
            () -> FileStorageUtils.validateFile(emptyFile, 1024, ".txt", "text/plain"));
    }

    @Test
    void validateFile_ShouldThrowExceptionForInvalidExtension() {
        MockMultipartFile file = new MockMultipartFile(
            "file", "test.exe", "application/octet-stream", "malicious content".getBytes());
            
        assertThrows(FileStorageException.class,
            () -> FileStorageUtils.validateFile(file, 1024, ".txt", "text/plain"));
    }

    @Test
    void validateFile_ShouldNotThrowForValidFile() {
        MockMultipartFile file = new MockMultipartFile(
            "file", "test.txt", "text/plain", "test content".getBytes());
            
        // Should not throw exception
        FileStorageUtils.validateFile(file, 1024, ".txt", "text/plain");
    }
}
