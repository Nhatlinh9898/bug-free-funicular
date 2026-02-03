package com.ecommerce.utils;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
public class ImageUtilTest {
    
    private static final String TEST_IMAGE_PATH = "src/test/resources/test-image.jpg";
    
    @Test
    public void testProcessImage() throws IOException {
        File file = new File(TEST_IMAGE_PATH);
        MockMultipartFile multipartFile = new MockMultipartFile(
            "file",
            file.getName(),
            "image/jpeg",
            Files.readAllBytes(file.toPath())
        );
        
        String processedImage = ImageUtil.processImage(multipartFile);
        assertNotNull(processedImage);
        assertTrue(processedImage.startsWith("data:image/jpeg;base64,"));
    }
    
    @Test
    public void testProcessImageWithInvalidFile() {
        MockMultipartFile multipartFile = new MockMultipartFile(
            "file",
            "invalid.txt",
            "text/plain",
            "invalid content".getBytes()
        );
        
        assertThrows(IllegalArgumentException.class, () -> {
            ImageUtil.processImage(multipartFile);
        });
    }
    
    @Test
    public void testProcessImageWithLargeFile() throws IOException {
        File file = new File(TEST_IMAGE_PATH);
        MockMultipartFile multipartFile = new MockMultipartFile(
            "file",
            file.getName(),
            "image/jpeg",
            Files.readAllBytes(file.toPath())
        );
        
        assertThrows(IllegalArgumentException.class, () -> {
            ImageUtil.processImage(multipartFile, 100); // Set max size to 100 bytes
        });
    }
    
    @Test
    public void testProcessImageWithNullFile() {
        assertThrows(NullPointerException.class, () -> {
            ImageUtil.processImage(null);
        });
    }
    
    @Test
    public void testProcessImageWithEmptyFile() {
        MockMultipartFile multipartFile = new MockMultipartFile(
            "file",
            "empty.jpg",
            "image/jpeg",
            new byte[0]
        );
        
        assertThrows(IllegalArgumentException.class, () -> {
            ImageUtil.processImage(multipartFile);
        });
    }
    
    @Test
    public void testProcessImageWithDifferentFormats() throws IOException {
        File file = new File(TEST_IMAGE_PATH);
        MockMultipartFile multipartFile = new MockMultipartFile(
            "file",
            file.getName(),
            "image/png",
            Files.readAllBytes(file.toPath())
        );
        
        String processedImage = ImageUtil.processImage(multipartFile);
        assertNotNull(processedImage);
        assertTrue(processedImage.startsWith("data:image/png;base64,"));
    }
    
    @Test
    public void testProcessImageWithCompression() throws IOException {
        File file = new File(TEST_IMAGE_PATH);
        MockMultipartFile multipartFile = new MockMultipartFile(
            "file",
            file.getName(),
            "image/jpeg",
            Files.readAllBytes(file.toPath())
        );
        
        String processedImage = ImageUtil.processImage(multipartFile, 0.5f);
        assertNotNull(processedImage);
        assertTrue(processedImage.startsWith("data:image/jpeg;base64,"));
    }
}
