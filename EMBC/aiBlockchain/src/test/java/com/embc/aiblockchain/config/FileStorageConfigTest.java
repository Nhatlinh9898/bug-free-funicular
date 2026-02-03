package com.embc.aiblockchain.config;

import com.embc.aiblockchain.config.properties.FileStorageProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.commons.CommonsMultipartResolver;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FileStorageConfigTest {

    @Mock
    private FileStorageProperties fileStorageProperties;

    @InjectMocks
    private FileStorageConfig fileStorageConfig;

    @Test
    void multipartResolver_ShouldReturnCommonsMultipartResolver() {
        // Given
        when(fileStorageProperties.getMaxFileSize()).thenReturn("10MB");
        when(fileStorageProperties.getMaxRequestSize()).thenReturn("10MB");

        // When
        CommonsMultipartResolver multipartResolver = fileStorageConfig.multipartResolver();

        // Then
        assertNotNull(multipartResolver);
        assertTrue(multipartResolver.isResolveLazily());
        assertEquals(10 * 1024 * 1024, multipartResolver.getFileUpload().getFileSizeMax());
        assertEquals(10 * 1024 * 1024, multipartResolver.getFileUpload().getSizeMax());
    }

    @Test
    void multipartResolver_ShouldHandleDifferentSizes() {
        // Test with different size formats
        when(fileStorageProperties.getMaxFileSize()).thenReturn("5MB");
        when(fileStorageProperties.getMaxRequestSize()).thenReturn("5MB");

        CommonsMultipartResolver multipartResolver = fileStorageConfig.multipartResolver();
        assertEquals(5 * 1024 * 1024, multipartResolver.getFileUpload().getFileSizeMax());

        // Test with KB
        when(fileStorageProperties.getMaxFileSize()).thenReturn("500KB");
        when(fileStorageProperties.getMaxRequestSize()).thenReturn("500KB");
        multipartResolver = fileStorageConfig.multipartResolver();
        assertEquals(500 * 1024, multipartResolver.getFileUpload().getFileSizeMax());

        // Test with GB
        when(fileStorageProperties.getMaxFileSize()).thenReturn("1GB");
        when(fileStorageProperties.getMaxRequestSize()).thenReturn("1GB");
        multipartResolver = fileStorageConfig.multipartResolver();
        assertEquals(1024L * 1024 * 1024, multipartResolver.getFileUpload().getFileSizeMax());
    }

    @Test
    void multipartResolver_ShouldHandleInvalidSizeFormat() {
        // Test with invalid format - should use default values
        when(fileStorageProperties.getMaxFileSize()).thenReturn("invalid");
        when(fileStorageProperties.getMaxRequestSize()).thenReturn("invalid");

        CommonsMultipartResolver multipartResolver = fileStorageConfig.multipartResolver();
        
        // Default values when parsing fails should be -1 (no limit)
        assertEquals(-1, multipartResolver.getFileUpload().getFileSizeMax());
        assertEquals(-1, multipartResolver.getFileUpload().getSizeMax());
    }

    @Test
    void corsFilter_ShouldReturnCorsFilter() {
        // When
        CorsFilter corsFilter = fileStorageConfig.corsFilter();

        // Then
        assertNotNull(corsFilter);
        
        // Verify CORS configuration
        UrlBasedCorsConfigurationSource source = (UrlBasedCorsConfigurationSource) corsFilter.getCorsProcessor();
        CorsConfiguration config = source.getCorsConfiguration(null);
        
        assertNotNull(config);
        assertArrayEquals(new String[]{"*"}, config.getAllowedOrigins().toArray());
        assertArrayEquals(new String[]{"POST", "GET", "PUT", "OPTIONS", "DELETE"}, config.getAllowedMethods().toArray());
        assertArrayEquals(new String[]{"*"}, config.getAllowedHeaders().toArray());
        assertTrue(config.getAllowCredentials());
        assertEquals(3600L, (long) config.getMaxAge());
    }
}
