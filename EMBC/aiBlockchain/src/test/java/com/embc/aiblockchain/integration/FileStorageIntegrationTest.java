package com.embc.aiblockchain.integration;

import com.embc.aiblockchain.config.properties.FileStorageProperties;
import com.embc.aiblockchain.controller.FileStorageController;
import com.embc.aiblockchain.exception.FileStorageException;
import com.embc.aiblockchain.service.FileStorageService;
import com.embc.aiblockchain.util.FileValidator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test")
class FileStorageIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockBean
    private FileStorageService fileStorageService;

    @MockBean
    private FileValidator fileValidator;

    @MockBean
    private FileStorageProperties fileStorageProperties;

    private MockMvc mockMvc;
    private MockHttpServletRequest request;

    private final String testUploadDir = "test-uploads";
    private final String testFileName = "test.txt";
    private final String testFileContent = "Test file content";

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        request = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        // Setup mock properties
        when(fileStorageProperties.getUploadDir()).thenReturn(testUploadDir);
        when(fileStorageProperties.getMaxFileSize()).thenReturn("10MB");
        when(fileStorageProperties.getMaxRequestSize()).thenReturn("10MB");
        when(fileStorageProperties.getAllowedExtensions()).thenReturn(".txt,.pdf");
        when(fileStorageProperties.getAllowedMimeTypes()).thenReturn("text/plain,application/pdf");
    }

    @AfterEach
    void tearDown() throws IOException {
        // Clean up test directory after each test
        Path testUploadPath = Paths.get(testUploadDir).toAbsolutePath().normalize();
        if (Files.exists(testUploadPath)) {
            Files.walk(testUploadPath)
                .filter(Files::isRegularFile)
                .map(Path::toFile)
                .forEach(java.io.File::delete);
        }
    }

    @Test
    void uploadFile_ShouldReturnSuccessResponse() throws Exception {
        // Given
        MockMultipartFile file = new MockMultipartFile(
            "file",
            testFileName,
            MediaType.TEXT_PLAIN_VALUE,
            testFileContent.getBytes(StandardCharsets.UTF_8)
        );

        when(fileStorageService.storeFile(any())).thenReturn(testFileName);
        when(fileStorageService.getContentType(anyString())).thenReturn("text/plain");
        when(fileStorageService.getFileSize(anyString())).thenReturn((long) testFileContent.length());

        // When & Then
        mockMvc.perform(MockMvcRequestBuilders.multipart("/api/files/upload")
                .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value(testFileName))
                .andExpect(jsonPath("$.fileType").value("text/plain"))
                .andExpect(jsonPath("$.size").value(testFileContent.length()));

        verify(fileStorageService, times(1)).storeFile(any());
        verify(fileValidator, times(1)).validateFile(any());
        verify(fileValidator, times(1)).validateFileSize(any());
    }

    @Test
    void downloadFile_ShouldReturnFile() throws Exception {
        // Given
        Resource resource = new org.springframework.core.io.ByteArrayResource(
            testFileContent.getBytes(StandardCharsets.UTF_8)
        );

        when(fileStorageService.fileExists(testFileName)).thenReturn(true);
        when(fileStorageService.loadFileAsResource(testFileName)).thenReturn(resource);
        when(fileStorageService.getContentType(testFileName)).thenReturn("text/plain");

        // When & Then
        mockMvc.perform(get("/api/files/download/{fileName:.+}", testFileName))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "text/plain"))
                .andExpect(header().exists("Content-Disposition"))
                .andExpect(content().bytes(testFileContent.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void listFiles_ShouldReturnFileList() throws Exception {
        // Given
        String[] fileNames = {"file1.txt", "file2.pdf"};
        when(fileStorageService.listAllFiles()).thenReturn(Arrays.stream(fileNames));
        
        // Mock file details
        for (String fileName : fileNames) {
            when(fileStorageService.getFileSize(fileName)).thenReturn(1024L);
            when(fileStorageService.getContentType(fileName)).thenReturn(
                fileName.endsWith(".txt") ? "text/plain" : "application/pdf"
            );
        }

        // When & Then
        mockMvc.perform(get("/api/files/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(fileNames.length))
                .andExpect(jsonPath("$[0].name").value(fileNames[0]))
                .andExpect(jsonPath("$[1].name").value(fileNames[1]));
    }

    @Test
    void deleteFile_ShouldReturnNoContent_WhenFileExists() throws Exception {
        // Given
        when(fileStorageService.fileExists(testFileName)).thenReturn(true);
        when(fileStorageService.deleteFile(testFileName)).thenReturn(true);

        // When & Then
        mockMvc.perform(delete("/api/files/{fileName}", testFileName))
                .andExpect(status().isNoContent());

        verify(fileStorageService, times(1)).deleteFile(testFileName);
    }

    @Test
    void deleteFile_ShouldReturnNotFound_WhenFileDoesNotExist() throws Exception {
        // Given
        when(fileStorageService.fileExists(testFileName)).thenReturn(false);
        // When & Then
        mockMvc.perform(delete("/api/files/{fileName}", testFileName))
                .andExpect(status().isNotFound());

        verify(fileStorageService, never()).deleteFile(anyString());
    }

    @Test
    void uploadFile_ShouldReturnBadRequest_WhenFileIsEmpty() throws Exception {
        // Given
        MockMultipartFile emptyFile = new MockMultipartFile(
            "file",
            "empty.txt",
            MediaType.TEXT_PLAIN_VALUE,
            new byte[0]
        );

        doThrow(new FileStorageException("File is empty"))
            .when(fileValidator).validateFile(emptyFile);

        // When & Then
        mockMvc.perform(MockMvcRequestBuilders.multipart("/api/files/upload")
                .file(emptyFile))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("File is empty"));
    }

    @Test
    void downloadFile_ShouldReturnNotFound_WhenFileDoesNotExist() throws Exception {
        // Given
        when(fileStorageService.fileExists(testFileName)).thenReturn(false);

        // When & Then
        mockMvc.perform(get("/api/files/download/{fileName:.+}", testFileName))
                .andExpect(status().isNotFound());
    }
}
