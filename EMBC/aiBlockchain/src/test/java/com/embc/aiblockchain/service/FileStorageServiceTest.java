package com.embc.aiblockchain.service;

import com.embc.aiblockchain.exception.FileStorageException;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.util.FileValidator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.util.FileSystemUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class FileStorageServiceTest {

    @Mock
    private FileValidator fileValidator;
    
    @InjectMocks
    private FileStorageService fileStorageService;

    @Mock
    private MultipartFile multipartFile;

    private final String testUploadDir = "test-uploads";
    private final String testFileName = "test.txt";
    private final String testFileContent = "Test file content";

    @BeforeAll
    void setUp() throws IOException {
        // Set up test upload directory
        Path testUploadPath = Paths.get(testUploadDir).toAbsolutePath().normalize();
        if (!Files.exists(testUploadPath)) {
            Files.createDirectories(testUploadPath);
        }
        
        // Initialize service with test directory
        ReflectionTestUtils.setField(fileStorageService, "uploadDir", testUploadDir);
        fileStorageService.init();
    }

    @AfterAll
    void tearDown() throws IOException {
        // Clean up test directory after all tests
        FileSystemUtils.deleteRecursively(Paths.get(testUploadDir));
    }

    @BeforeEach
    void setUpTest() throws IOException {
        // Reset mocks before each test
        reset(multipartFile);
        
        // Clean up test files before each test
        Files.walk(Paths.get(testUploadDir))
            .filter(Files::isRegularFile)
            .map(Path::toFile)
            .forEach(java.io.File::delete);
    }

    @Test
    void storeFile_ShouldStoreFileSuccessfully() throws IOException {
        // Given
        when(multipartFile.getOriginalFilename()).thenReturn("test.txt");
        when(multipartFile.getContentType()).thenReturn("text/plain");
        when(multipartFile.getInputStream())
            .thenReturn(new ByteArrayInputStream(testFileContent.getBytes(StandardCharsets.UTF_8)));

        // When
        String storedFileName = fileStorageService.storeFile(multipartFile);

        // Then
        assertNotNull(storedFileName);
        assertTrue(storedFileName.startsWith("file_"));
        assertTrue(storedFileName.endsWith(".txt"));
        assertTrue(Files.exists(Paths.get(testUploadDir).resolve(storedFileName)));
    }
    
    @Test
    void storeFile_ShouldThrowException_WhenFileIsEmpty() {
        // Given
        when(multipartFile.isEmpty()).thenReturn(true);
        
        // When & Then
        assertThrows(FileStorageException.class, () -> fileStorageService.storeFile(multipartFile));
    }
    
    @Test
    void storeFile_ShouldThrowException_WhenFileNameContainsPathTraversal() {
        // Given
        when(multipartFile.getOriginalFilename()).thenReturn("../malicious.txt");
        
        // When & Then
        assertThrows(FileStorageException.class, () -> fileStorageService.storeFile(multipartFile));
    }
    
    @Test
    void storeFile_ShouldUseFileValidator() throws IOException {
        // Given
        when(multipartFile.getOriginalFilename()).thenReturn("test.txt");
        when(multipartFile.getContentType()).thenReturn("text/plain");
        when(multipartFile.getInputStream())
            .thenReturn(new ByteArrayInputStream(testFileContent.getBytes(StandardCharsets.UTF_8)));
            
        // When
        fileStorageService.storeFile(multipartFile);
        
        // Then
        verify(fileValidator, times(1)).validateFile(multipartFile);
        verify(fileValidator, times(1)).validateFileSize(multipartFile);
    }
    
    @Test
    void storeFile_ShouldHandleFileExtensionCorrectly() throws IOException {
        // Given
        when(multipartFile.getOriginalFilename()).thenReturn("test.data");
        when(multipartFile.getContentType()).thenReturn("application/octet-stream");
        when(multipartFile.getInputStream())
            .thenReturn(new ByteArrayInputStream(testFileContent.getBytes(StandardCharsets.UTF_8)));
            
        // When
        String storedFileName = fileStorageService.storeFile(multipartFile);
        
        // Then
        assertTrue(storedFileName.endsWith(".data"));
    }
    
    @Test
    void storeFile_ShouldHandleFilesWithoutExtension() throws IOException {
        // Given
        when(multipartFile.getOriginalFilename()).thenReturn("test");
        when(multipartFile.getContentType()).thenReturn("application/octet-stream");
        when(multipartFile.getInputStream())
            .thenReturn(new ByteArrayInputStream(testFileContent.getBytes(StandardCharsets.UTF_8)));
            
        // When
        String storedFileName = fileStorageService.storeFile(multipartFile);
        
        // Then
        assertFalse(storedFileName.contains("."));
    }
    
    @Test
    void copyFile_ShouldCreateCopyOfFile() throws IOException {
        // Given
        Path sourceFile = Paths.get(testUploadDir, "source.txt");
        Files.write(sourceFile, testFileContent.getBytes(StandardCharsets.UTF_8));
        
        // When
        String targetFileName = "target.txt";
        String copiedFilePath = fileStorageService.copyFile("source.txt", targetFileName);
        
        // Then
        assertNotNull(copiedFilePath);
        Path targetFile = Paths.get(testUploadDir, targetFileName);
        assertTrue(Files.exists(targetFile));
        assertEquals(testFileContent, new String(Files.readAllBytes(targetFile), StandardCharsets.UTF_8));
    }

    @Test
    void loadFileAsResource_ShouldReturnResource_WhenFileExists() throws IOException {
        // Given
        Path testFile = Paths.get(testUploadDir, testFileName);
        Files.write(testFile, testFileContent.getBytes(StandardCharsets.UTF_8));

        // When
        Resource resource = fileStorageService.loadFileAsResource(testFileName);

        // Then
        assertNotNull(resource);
        assertTrue(resource.exists());
        assertEquals(testFileContent, new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8));
    }

    @Test
    void loadFileAsResource_ShouldThrowException_WhenFileNotExists() {
        // When & Then
        assertThrows(ResourceNotFoundException.class, 
            () -> fileStorageService.loadFileAsResource("non-existent-file.txt"));
    }

    @Test
    void deleteFile_ShouldDeleteFile_WhenFileExists() throws IOException {
        // Given
        Path testFile = Paths.get(testUploadDir, testFileName);
        Files.write(testFile, testFileContent.getBytes(StandardCharsets.UTF_8));
        assertTrue(Files.exists(testFile));

        // When
        boolean result = fileStorageService.deleteFile(testFileName);

        // Then
        assertTrue(result);
        assertFalse(Files.exists(testFile));
    }


    @Test
    void deleteFile_ShouldReturnFalse_WhenFileNotExists() {
        // When
        boolean result = fileStorageService.deleteFile("non-existent-file.txt");

        // Then
        assertFalse(result);
    }


    @Test
    void fileExists_ShouldReturnTrue_WhenFileExists() throws IOException {
        // Given
        Path testFile = Paths.get(testUploadDir, testFileName);
        Files.write(testFile, testFileContent.getBytes(StandardCharsets.UTF_8));

        // When
        boolean exists = fileStorageService.fileExists(testFileName);

        // Then
        assertTrue(exists);
    }


    @Test
    void fileExists_ShouldReturnFalse_WhenFileNotExists() {
        // When
        boolean exists = fileStorageService.fileExists("non-existent-file.txt");

        // Then
        assertFalse(exists);
    }


    @Test
    void getFilePath_ShouldReturnCorrectPath() {
        // When
        String filePath = fileStorageService.getFilePath(testFileName);

        // Then
        assertNotNull(filePath);
        assertTrue(filePath.endsWith(testUploadDir + "/" + testFileName));
    }

    @Test
    void createDirectory_ShouldCreateNewDirectory() {
        // Given
        String dirName = "test-dir";

        // When
        String createdDirPath = fileStorageService.createDirectory(dirName);
        
        // Then
        assertNotNull(createdDirPath);
        assertTrue(createdDirPath.endsWith(dirName));
        assertTrue(Files.exists(Paths.get(createdDirPath)));
    }

    @Test
    void getFileSize_ShouldReturnFileSize_WhenFileExists() throws IOException {
        // Given
        Path testFile = Paths.get(testUploadDir, testFileName);
        Files.write(testFile, testFileContent.getBytes(StandardCharsets.UTF_8));
        assertTrue(Files.exists(testFile));

        // When
        long fileSize = fileStorageService.getFileSize(testFileName);

        // Then
        assertEquals(testFileContent.length(), fileSize);
    }

    @Test
    void getContentType_ShouldReturnContentType_WhenFileExists() throws IOException {
        // Given
        Path testFile = Paths.get(testUploadDir, testFileName);
        Files.write(testFile, testFileContent.getBytes(StandardCharsets.UTF_8));

        // When
        String contentType = fileStorageService.getContentType(testFileName);

        // Then
        assertNotNull(contentType);
        assertEquals("text/plain", contentType);
    }

    @Test
    void copyAndRenameFile_ShouldWorkCorrectly() throws IOException {
        // Given
        String sourceFile = "source.txt";
        String targetFile = "target.txt";
        Path sourcePath = Paths.get(testUploadDir, sourceFile);
        Files.write(sourcePath, testFileContent.getBytes(StandardCharsets.UTF_8));

        // When - Test copy
        String copiedFilePath = fileStorageService.copyFile(sourceFile, targetFile);
        
        // Then
        assertNotNull(copiedFilePath);
        assertTrue(Files.exists(Paths.get(testUploadDir, targetFile)));
        
        // When - Test rename
        String newFileName = "renamed.txt";
        String renamedFilePath = fileStorageService.renameFile(targetFile, newFileName);
        
        // Then
        assertNotNull(renamedFilePath);
        assertFalse(Files.exists(Paths.get(testUploadDir, targetFile)));
        assertTrue(Files.exists(Paths.get(testUploadDir, newFileName)));
    }

    @Test
    void listAllFiles_ShouldReturnListOfFiles() throws IOException {
        // Given
        String[] testFiles = {"file1.txt", "file2.txt", "file3.txt"};
        for (String fileName : testFiles) {
            Files.write(Paths.get(testUploadDir, fileName), testFileContent.getBytes(StandardCharsets.UTF_8));
        }

        // When
        List<String> files = fileStorageService.listAllFiles().collect(Collectors.toList());

        // Then
        assertNotNull(files);
        assertEquals(3, files.size());
        assertTrue(files.containsAll(List.of(testFiles)));
    }
}
