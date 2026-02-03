package com.embc.aiblockchain.controller;

import com.embc.aiblockchain.exception.FileStorageException;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.service.FileStorageService;
import com.embc.aiblockchain.util.FileValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileStorageControllerTest {

    @Mock
    private FileStorageService fileStorageService;
    
    @Mock
    private FileValidator fileValidator;

    @InjectMocks
    private FileStorageController fileStorageController;

    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        request = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @Test
    void uploadFile_ShouldReturnFileInfo() throws IOException {
        // Given
        String fileName = "test.txt";
        String fileContent = "Test file content";
        MultipartFile file = new MockMultipartFile(
            "file", 
            fileName, 
            "text/plain", 
            fileContent.getBytes(StandardCharsets.UTF_8)
        );

        when(fileStorageService.storeFile(any(MultipartFile.class))).thenReturn(fileName);
        when(fileStorageService.getContentType(anyString())).thenReturn("text/plain");
        when(fileStorageService.getFileSize(anyString())).thenReturn((long) fileContent.length());

        // When
        ResponseEntity<?> response = fileStorageController.uploadFile(file);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof FileStorageController.FileUploadResponse);
        
        FileStorageController.FileUploadResponse responseBody = 
            (FileStorageController.FileUploadResponse) response.getBody();
        assertNotNull(responseBody);
        assertEquals(fileName, responseBody.getFileName());
        assertEquals("text/plain", responseBody.getFileType());
        assertEquals(fileContent.length(), responseBody.getSize());
    }
        // Given
        String fileName = "test.txt";
        String fileContent = "Test file content";
        MultipartFile file = new MockMultipartFile(
            "file", 
            fileName, 
            "text/plain", 
            fileContent.getBytes(StandardCharsets.UTF_8)
        );

        when(fileStorageService.storeFile(any(MultipartFile.class))).thenReturn(fileName);
        when(fileStorageService.getContentType(anyString())).thenReturn("text/plain");

        // When
        ResponseEntity<?> response = fileStorageController.uploadFile(file);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof FileStorageController.FileUploadResponse);
        
        FileStorageController.FileUploadResponse responseBody = 
            (FileStorageController.FileUploadResponse) response.getBody();
        assertNotNull(responseBody);
        assertEquals(fileName, responseBody.getFileName());
        assertTrue(responseBody.getFileDownloadUri().contains("/api/files/download/" + fileName));
        assertEquals("text/plain", responseBody.getFileType());
        assertEquals(file.getSize(), responseBody.getSize());
    }

    @Test
    void downloadFile_ShouldReturnFileResource() throws IOException {
        // Given
        String fileName = "test.txt";
        String fileContent = "Test file content";
        Resource resource = new ByteArrayResource(fileContent.getBytes(StandardCharsets.UTF_8));

        when(fileStorageService.fileExists(fileName)).thenReturn(true);
        when(fileStorageService.loadFileAsResource(fileName)).thenReturn(resource);
        when(fileStorageService.getContentType(fileName)).thenReturn("text/plain");

        // When
        ResponseEntity<?> response = fileStorageController.downloadFile(fileName);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(resource, response.getBody());
        assertEquals("text/plain", response.getHeaders().getContentType().toString());
        assertTrue(response.getHeaders().getContentDisposition().getFilename().contains(fileName));
    }
        // Given
        String fileName = "test.txt";
        String fileContent = "Test file content";
        Resource resource = new ByteArrayResource(fileContent.getBytes(StandardCharsets.UTF_8));

        when(fileStorageService.loadFileAsResource(fileName)).thenReturn(resource);

        // When
        ResponseEntity<Resource> response = fileStorageController.downloadFile(fileName, request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(resource, response.getBody());
        assertNotNull(response.getHeaders().getContentDisposition());
        assertTrue(response.getHeaders().getContentDisposition().getFilename().contains(fileName));
    }

    @Test
    void downloadFile_ShouldReturnNotFound_WhenFileDoesNotExist() {
        // Given
        String fileName = "non-existent-file.txt";
        when(fileStorageService.fileExists(fileName)).thenReturn(false);

        // When
        ResponseEntity<?> response = fileStorageController.downloadFile(fileName);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
    
    @Test
    void uploadFile_ShouldReturnBadRequest_WhenFileIsEmpty() throws IOException {
        // Given
        MultipartFile emptyFile = new MockMultipartFile(
            "file", 
            "empty.txt", 
            "text/plain", 
            new byte[0]
        );
        
        when(fileStorageService.storeFile(emptyFile)).thenThrow(new FileStorageException("File is empty"));

        // When
        ResponseEntity<?> response = fileStorageController.uploadFile(emptyFile);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody() instanceof java.util.Map);
        
        @SuppressWarnings("unchecked")
        java.util.Map<String, String> body = (java.util.Map<String, String>) response.getBody();
        assertEquals("File is empty", body.get("error"));
    }
        // Given
        String fileName = "non-existent-file.txt";
        when(fileStorageService.loadFileAsResource(fileName))
            .thenThrow(new ResourceNotFoundException("File", "filename", fileName));

        // When & Then
        assertThrows(ResourceNotFoundException.class, 
            () -> fileStorageController.downloadFile(fileName, request));
    }

    @Test
    void listFiles_ShouldReturnFileList() throws Exception {
        // Given
        String fileName1 = "file1.txt";
        String fileName2 = "file2.txt";
        
        when(fileStorageService.listAllFiles())
            .thenReturn(Arrays.asList(fileName1, fileName2).stream());
            
        Resource resource1 = new ByteArrayResource("content1".getBytes());
        Resource resource2 = new ByteArrayResource("content2".getBytes());
        
        when(fileStorageService.loadFileAsResource(fileName1)).thenReturn(resource1);
        when(fileStorageService.loadFileAsResource(fileName2)).thenReturn(resource2);
        
        when(fileStorageService.getContentType(fileName1)).thenReturn("text/plain");
        when(fileStorageService.getContentType(fileName2)).thenReturn("text/plain");
        
        when(fileStorageService.getFileSize(fileName1)).thenReturn(8L);
        when(fileStorageService.getFileSize(fileName2)).thenReturn(8L);

        // When
        ResponseEntity<?> response = fileStorageController.listFiles();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof List);
        
        @SuppressWarnings("unchecked")
        List<FileStorageController.FileInfo> fileInfos = (List<FileStorageController.FileInfo>) response.getBody();
        assertNotNull(fileInfos);
        assertEquals(2, fileInfos.size());
        
        FileStorageController.FileInfo fileInfo1 = fileInfos.get(0);
        assertTrue(fileInfo1.getUrl().contains(fileName1));
        assertEquals("text/plain", fileInfo1.getType());
        assertEquals(8L, fileInfo1.getSize());
    }
        // Given
        String fileName1 = "file1.txt";
        String fileName2 = "file2.txt";
        when(fileStorageService.listAllFiles())
            .thenReturn(Arrays.asList(fileName1, fileName2).stream());
        when(fileStorageService.getFileSize(anyString())).thenReturn(1024L);
        when(fileStorageService.getContentType(anyString())).thenReturn("text/plain");

        // When
        ResponseEntity<List<FileStorageController.FileInfo>> response = fileStorageController.getListFiles();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        
        List<FileStorageController.FileInfo> fileInfos = response.getBody();
        assertTrue(fileInfos.stream().anyMatch(f -> f.getName().equals(fileName1)));
        assertTrue(fileInfos.stream().anyMatch(f -> f.getName().equals(fileName2)));
        
        for (FileStorageController.FileInfo fileInfo : fileInfos) {
            assertTrue(fileInfo.getUrl().contains("/api/files/download/" + fileInfo.getName()));
            assertEquals("text/plain", fileInfo.getType());
            assertEquals(1024L, fileInfo.getSize());
        }
    }

    @Test
    void deleteFile_ShouldDeleteFileSuccessfully() {
        // Given
        String fileName = "file-to-delete.txt";
        when(fileStorageService.fileExists(fileName)).thenReturn(true);
        when(fileStorageService.deleteFile(fileName)).thenReturn(true);

        // When
        ResponseEntity<?> response = fileStorageController.deleteFile(fileName);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(fileStorageService, times(1)).deleteFile(fileName);
    }
        // Given
        String fileName = "file-to-delete.txt";
        when(fileStorageService.deleteFile(fileName)).thenReturn(true);

        // When
        ResponseEntity<?> response = fileStorageController.deleteFile(fileName);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(fileStorageService, times(1)).deleteFile(fileName);
    }

    @Test
    void deleteFile_ShouldReturnNotFound_WhenFileDoesNotExist() {
        // Given
        String fileName = "non-existent-file.txt";
        when(fileStorageService.fileExists(fileName)).thenReturn(false);

        // When
        ResponseEntity<?> response = fileStorageController.deleteFile(fileName);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
    
    @Test
    void deleteFile_ShouldReturnInternalServerError_WhenDeletionFails() {
        // Given
        String fileName = "file-to-delete.txt";
        when(fileStorageService.fileExists(fileName)).thenReturn(true);
        when(fileStorageService.deleteFile(fileName)).thenReturn(false);

        // When
        ResponseEntity<?> response = fileStorageController.deleteFile(fileName);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody() instanceof java.util.Map);
        
        @SuppressWarnings("unchecked")
        java.util.Map<String, String> body = (java.util.Map<String, String>) response.getBody();
        assertTrue(body.get("error").contains("Could not delete file:"));
    }
        // Given
        String fileName = "non-existent-file.txt";
        when(fileStorageService.deleteFile(fileName)).thenReturn(false);

        // When & Then
        assertThrows(ResourceNotFoundException.class, 
            () -> fileStorageController.deleteFile(fileName));
    }
}
