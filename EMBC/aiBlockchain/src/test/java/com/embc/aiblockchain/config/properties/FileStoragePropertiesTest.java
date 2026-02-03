package com.embc.aiblockchain.config.properties;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileStoragePropertiesTest {

    private FileStorageProperties fileStorageProperties;

    @BeforeEach
    void setUp() {
        fileStorageProperties = new FileStorageProperties();
        
        // Set up test data
        ReflectionTestUtils.setField(fileStorageProperties, "uploadDir", "/test/upload/dir");
        ReflectionTestUtils.setField(fileStorageProperties, "maxFileSize", "10MB");
        ReflectionTestUtils.setField(fileStorageProperties, "maxRequestSize", "10MB");
        ReflectionTestUtils.setField(fileStorageProperties, "allowedExtensions", ".txt,.pdf,.jpg");
        ReflectionTestUtils.setField(fileStorageProperties, "allowedMimeTypes", "text/plain,application/pdf,image/jpeg");
    }

    @Test
    void getUploadDir_ShouldReturnCorrectValue() {
        assertEquals("/test/upload/dir", fileStorageProperties.getUploadDir());
    }

    @Test
    void setUploadDir_ShouldSetCorrectValue() {
        fileStorageProperties.setUploadDir("/new/upload/dir");
        assertEquals("/new/upload/dir", fileStorageProperties.getUploadDir());
    }

    @Test
    void getMaxFileSize_ShouldReturnCorrectValue() {
        assertEquals("10MB", fileStorageProperties.getMaxFileSize());
    }

    @Test
    void setMaxFileSize_ShouldSetCorrectValue() {
        fileStorageProperties.setMaxFileSize("20MB");
        assertEquals("20MB", fileStorageProperties.getMaxFileSize());
    }

    @Test
    void getMaxRequestSize_ShouldReturnCorrectValue() {
        assertEquals("10MB", fileStorageProperties.getMaxRequestSize());
    }

    @Test
    void setMaxRequestSize_ShouldSetCorrectValue() {
        fileStorageProperties.setMaxRequestSize("20MB");
        assertEquals("20MB", fileStorageProperties.getMaxRequestSize());
    }

    @Test
    void getAllowedExtensions_ShouldReturnListOfExtensions() {
        List<String> expected = Arrays.asList(".txt", ".pdf", ".jpg");
        assertEquals(expected, fileStorageProperties.getAllowedExtensions());
    }

    @Test
    void setAllowedExtensions_ShouldSetExtensionsCorrectly() {
        fileStorageProperties.setAllowedExtensions(".png,.gif");
        List<String> expected = Arrays.asList(".png", ".gif");
        assertEquals(expected, fileStorageProperties.getAllowedExtensions());
    }

    @Test
    void getAllowedMimeTypes_ShouldReturnListOfMimeTypes() {
        List<String> expected = Arrays.asList("text/plain", "application/pdf", "image/jpeg");
        assertEquals(expected, fileStorageProperties.getAllowedMimeTypes());
    }

    @Test
    void setAllowedMimeTypes_ShouldSetMimeTypesCorrectly() {
        fileStorageProperties.setAllowedMimeTypes("image/png,image/gif");
        List<String> expected = Arrays.asList("image/png", "image/gif");
        assertEquals(expected, fileStorageProperties.getAllowedMimeTypes());
    }

    @Test
    void testToString_ShouldReturnStringRepresentation() {
        String expected = "FileStorageProperties{" +
                "uploadDir='/test/upload/dir', " +
                "maxFileSize='10MB', " +
                "maxRequestSize='10MB', " +
                "allowedExtensions='.txt,.pdf,.jpg', " +
                "allowedMimeTypes='text/plain,application/pdf,image/jpeg'" +
                '}';
        assertEquals(expected, fileStorageProperties.toString());
    }

    @Test
    void testEqualsAndHashCode() {
        FileStorageProperties another = new FileStorageProperties();
        ReflectionTestUtils.setField(another, "uploadDir", "/test/upload/dir");
        ReflectionTestUtils.setField(another, "maxFileSize", "10MB");
        ReflectionTestUtils.setField(another, "maxRequestSize", "10MB");
        ReflectionTestUtils.setField(another, "allowedExtensions", ".txt,.pdf,.jpg");
        ReflectionTestUtils.setField(another, "allowedMimeTypes", "text/plain,application/pdf,image/jpeg");

        assertEquals(fileStorageProperties, another);
        assertEquals(fileStorageProperties.hashCode(), another.hashCode());

        // Test inequality
        another.setUploadDir("/different/dir");
        assertNotEquals(fileStorageProperties, another);
    }
}
