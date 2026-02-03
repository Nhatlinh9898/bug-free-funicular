package com.embc.aiblockchain;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
class FileStorageApplicationTest {

    @Test
    void contextLoads() {
        // This test will fail if the application context cannot start
        assertTrue(true);
    }
}
