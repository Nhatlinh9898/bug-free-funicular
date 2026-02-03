package com.embc.aiblockchain.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FileStorageResponseTest {

    @Test
    void fileUploadResponse_ShouldWorkCorrectly() {
        // Given
        String fileName = "test.txt";
        String fileDownloadUri = "http://example.com/api/files/download/test.txt";
        String fileType = "text/plain";
        long size = 1024L;

        // When
        FileStorageController.FileUploadResponse response = 
            new FileStorageController.FileUploadResponse(fileName, fileDownloadUri, fileType, size);

        // Then
        assertNotNull(response);
        assertEquals(fileName, response.getFileName());
        assertEquals(fileDownloadUri, response.getFileDownloadUri());
        assertEquals(fileType, response.getFileType());
        assertEquals(size, response.getSize());
        
        // Test setters
        response.setFileName("newfile.txt");
        response.setFileDownloadUri("http://example.com/api/files/download/newfile.txt");
        response.setFileType("application/octet-stream");
        response.setSize(2048L);
        
        assertEquals("newfile.txt", response.getFileName());
        assertEquals("http://example.com/api/files/download/newfile.txt", response.getFileDownloadUri());
        assertEquals("application/octet-stream", response.getFileType());
        assertEquals(2048L, response.getSize());
        
        // Test toString
        assertNotNull(response.toString());
        assertTrue(response.toString().contains("newfile.txt"));
    }

    @Test
    void fileInfo_ShouldWorkCorrectly() {
        // Given
        String name = "test.txt";
        String url = "http://example.com/api/files/download/test.txt";
        String type = "text/plain";
        long size = 1024L;

        // When
        FileStorageController.FileInfo fileInfo = 
            new FileStorageController.FileInfo(name, url, type, size);

        // Then
        assertNotNull(fileInfo);
        assertEquals(name, fileInfo.getName());
        assertEquals(url, fileInfo.getUrl());
        assertEquals(type, fileInfo.getType());
        assertEquals(size, fileInfo.getSize());
        
        // Test setters
        fileInfo.setName("newfile.txt");
        fileInfo.setUrl("http://example.com/api/files/download/newfile.txt");
        fileInfo.setType("application/octet-stream");
        fileInfo.setSize(2048L);
        
        assertEquals("newfile.txt", fileInfo.getName());
        assertEquals("http://example.com/api/files/download/newfile.txt", fileInfo.getUrl());
        assertEquals("application/octet-stream", fileInfo.getType());
        assertEquals(2048L, fileInfo.getSize());
        
        // Test equals and hashCode
        FileStorageController.FileInfo sameFileInfo = 
            new FileStorageController.FileInfo("newfile.txt", 
                "http://example.com/api/files/download/newfile.txt", 
                "application/octet-stream", 
                2048L);
                
        assertEquals(fileInfo, sameFileInfo);
        assertEquals(fileInfo.hashCode(), sameFileInfo.hashCode());
        
        // Test toString
        assertNotNull(fileInfo.toString());
        assertTrue(fileInfo.toString().contains("newfile.txt"));
    }

    @Test
    void fileInfo_EqualsAndHashCode_ShouldWorkCorrectly() {
        // Given
        FileStorageController.FileInfo fileInfo1 = 
            new FileStorageController.FileInfo("file1.txt", "url1", "type1", 100L);
            
        FileStorageController.FileInfo fileInfo2 = 
            new FileStorageController.FileInfo("file1.txt", "url1", "type1", 100L);
            
        FileStorageController.FileInfo fileInfo3 = 
            new FileStorageController.FileInfo("file2.txt", "url2", "type2", 200L);
        
        // Test equals
        assertEquals(fileInfo1, fileInfo2);
        assertNotEquals(fileInfo1, fileInfo3);
        assertNotEquals(fileInfo1, null);
        assertNotEquals(fileInfo1, new Object());
        
        // Test hashCode
        assertEquals(fileInfo1.hashCode(), fileInfo2.hashCode());
        assertNotEquals(fileInfo1.hashCode(), fileInfo3.hashCode());
    }
}
