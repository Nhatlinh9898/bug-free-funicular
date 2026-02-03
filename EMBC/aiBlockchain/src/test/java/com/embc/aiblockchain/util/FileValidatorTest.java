package com.embc.aiblockchain.util;

import com.embc.aiblockchain.config.properties.FileStorageProperties;
import com.embc.aiblockchain.exception.FileStorageException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FileValidatorTest {

    @Mock
    private FileStorageProperties fileStorageProperties;

    @InjectMocks
    private FileValidator fileValidator;

    private MultipartFile validFile;
    private MultipartFile emptyFile;
    private MultipartFile invalidExtensionFile;
    private MultipartFile largeFile;

    @BeforeEach
    void setUp() {
        // Setup test files
        validFile = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "Test file content".getBytes()
        );

        emptyFile = new MockMultipartFile(
                "file",
                "empty.txt",
                "text/plain",
                new byte[0]
        );

        invalidExtensionFile = new MockMultipartFile(
                "file",
                "test.exe",
                "application/octet-stream",
                "Malicious content".getBytes()
        );

        largeFile = new MockMultipartFile(
                "file",
                "large.txt",
                "text/plain",
                new byte[11 * 1024 * 1024] // 11MB > 10MB limit
        );

        // Setup mock properties
        when(fileStorageProperties.getAllowedExtensions())
                .thenReturn(Arrays.asList(".txt", ".pdf", ".jpg"));
        when(fileStorageProperties.getAllowedMimeTypes())
                .thenReturn(Arrays.asList("text/plain", "application/pdf", "image/jpeg"));
        when(fileStorageProperties.getMaxFileSize()).thenReturn("10MB");
    }

    @Test
    void validateFile_ShouldNotThrowException_WhenFileIsValid() {
        assertDoesNotThrow(() -> fileValidator.validateFile(validFile));
    }

    @Test
    void validateFile_ShouldThrowException_WhenFileIsEmpty() {
        assertThrows(FileStorageException.class, 
                () -> fileValidator.validateFile(emptyFile));
    }

    @Test
    void validateFile_ShouldThrowException_WhenFileHasInvalidExtension() {
        assertThrows(FileStorageException.class, 
                () -> fileValidator.validateFile(invalidExtensionFile));
    }

    @Test
    void validateFileSize_ShouldThrowException_WhenFileIsTooLarge() {
        assertThrows(FileStorageException.class, 
                () -> fileValidator.validateFileSize(largeFile));
    }

    @Test
    void getFileExtension_ShouldReturnCorrectExtension() {
        assertEquals("txt", fileValidator.getFileExtension("test.txt"));
        assertEquals("jpg", fileValidator.getFileExtension("image.test.jpg"));
        assertEquals("", fileValidator.getFileExtension("no_extension"));
        assertEquals("", fileValidator.getFileExtension(""));
        assertEquals("", fileValidator.getFileExtension(null));
    }

    @Test
    void generateFileName_ShouldGenerateValidFileName() {
        String fileName = fileValidator.generateFileName("prefix", "txt");
        assertTrue(fileName.startsWith("prefix_"));
        assertTrue(fileName.endsWith(".txt"));
        
        fileName = fileValidator.generateFileName("test", null);
        assertTrue(fileName.startsWith("test_"));
        assertFalse(fileName.endsWith("."));
    }

    @Test
    void parseSize_ShouldParseSizeCorrectly() {
        FileValidator validator = new FileValidator(fileStorageProperties);
        
        assertEquals(1024, validator.parseSize("1KB"));
        assertEquals(1024 * 1024, validator.parseSize("1MB"));
        assertEquals(1024 * 1024 * 1024, validator.parseSize("1GB"));
        assertEquals(123, validator.parseSize("123"));
        assertEquals(Long.MAX_VALUE, validator.parseSize(""));
        assertEquals(Long.MAX_VALUE, validator.parseSize(null));
    }
}
