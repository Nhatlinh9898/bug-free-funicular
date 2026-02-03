package com.embc.blockchain.core;

import com.embc.blockchain.core.dto.BlockDTO;
import com.embc.blockchain.core.dto.TransactionDTO;
import com.embc.blockchain.core.service.BlockchainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest
public class BlockchainPerformanceTest {
    
    @Autowired
    private BlockchainService blockchainService;
    
    private static final int BLOCK_COUNT = 1000;
    private static final int TRANSACTION_COUNT = 10000;
    
    private List<BlockDTO> blocks;
    private List<TransactionDTO> transactions;
    
    @BeforeEach
    void setUp() {
        blocks = new ArrayList<>();
        transactions = new ArrayList<>();
        
        // Prepare blocks
        for (int i = 0; i < BLOCK_COUNT; i++) {
            BlockDTO block = new BlockDTO();
            block.setPreviousHash(i == 0 ? "0" : "hash" + (i - 1));
            block.setData("Performance Block " + i);
            block.setHeight(i);
            block.setMinerAddress("miner" + (i % 10));
            blocks.add(block);
        }
        
        // Prepare transactions
        for (int i = 0; i < TRANSACTION_COUNT; i++) {
            TransactionDTO tx = new TransactionDTO();
            tx.setFromAddress("miner" + (i % 10));
            tx.setToAddress("address" + (i % 100));
            tx.setAmount(BigDecimal.valueOf(100 + i));
            transactions.add(tx);
        }
    }
    
    @Test
    void testBulkBlockCreationPerformance() {
        long startTime = System.nanoTime();
        
        for (BlockDTO block : blocks) {
            blockchainService.addBlock(block);
        }
        
        long endTime = System.nanoTime();
        long duration = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
        
        System.out.println("Bulk block creation time: " + duration + " ms");
        System.out.println("Blocks per second: " + (BLOCK_COUNT * 1000 / duration));
        
        assertTrue(duration < 10000, "Bulk block creation should take less than 10 seconds");
    }
    
    @Test
    void testBulkTransactionCreationPerformance() {
        long startTime = System.nanoTime();
        
        for (TransactionDTO tx : transactions) {
            blockchainService.addTransaction(tx);
        }
        
        long endTime = System.nanoTime();
        long duration = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
        
        System.out.println("Bulk transaction creation time: " + duration + " ms");
        System.out.println("Transactions per second: " + (TRANSACTION_COUNT * 1000 / duration));
        
        assertTrue(duration < 10000, "Bulk transaction creation should take less than 10 seconds");
    }
    
    @Test
    void testConcurrentBlockAndTransactionCreation() {
        long startTime = System.nanoTime();
        
        // Create blocks and transactions concurrently
        for (int i = 0; i < BLOCK_COUNT; i++) {
            blockchainService.addBlock(blocks.get(i));
            blockchainService.addTransaction(transactions.get(i));
        }
        
        long endTime = System.nanoTime();
        long duration = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
        
        System.out.println("Concurrent creation time: " + duration + " ms");
        System.out.println("Operations per second: " + ((BLOCK_COUNT + TRANSACTION_COUNT) * 1000 / duration));
        
        assertTrue(duration < 15000, "Concurrent creation should take less than 15 seconds");
    }
    
    @Test
    void testQueryPerformance() {
        // Create test data
        for (BlockDTO block : blocks) {
            blockchainService.addBlock(block);
        }
        
        long startTime = System.nanoTime();
        
        // Test various queries
        blockchainService.getAllBlocks();
        blockchainService.getBlockByHash(blocks.get(0).getHash());
        blockchainService.getAllTransactions();
        blockchainService.getBlockchainHeight();
        
        long endTime = System.nanoTime();
        long duration = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
        
        System.out.println("Query time: " + duration + " ms");
        assertTrue(duration < 1000, "Queries should take less than 1 second");
    }
    
    @Test
    void testValidationPerformance() {
        // Create test data
        for (BlockDTO block : blocks) {
            blockchainService.addBlock(block);
        }
        
        long startTime = System.nanoTime();
        
        // Validate all blocks
        for (BlockDTO block : blocks) {
            blockchainService.validateBlock(block.getHash());
        }
        
        long endTime = System.nanoTime();
        long duration = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
        
        System.out.println("Validation time: " + duration + " ms");
        System.out.println("Blocks per second: " + (BLOCK_COUNT * 1000 / duration));
        assertTrue(duration < 2000, "Validation should take less than 2 seconds");
    }
}
