package com.embc.blockchain.core;

import com.embc.blockchain.core.model.Block;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
class BlockTest {
    
    private Block block;
    
    @BeforeEach
    void setUp() {
        block = new Block("0", "Genesis Block");
        block.setNonce(0);
        block.setHeight(0);
        block.setDifficulty(1);
        block.setMinerAddress("miner1");
        block.setNetworkId("mainnet");
        block.setConsensusAlgorithm("PoW");
        block.setVersion("1.0");
        block.setStatus("pending");
        block.calculateHash();
    }
    
    @Test
    void testBlockCreation() {
        assertNotNull(block.getHash());
        assertEquals(0, block.getNonce());
        assertEquals(0, block.getHeight());
        assertEquals(1, block.getDifficulty());
        assertEquals("miner1", block.getMinerAddress());
        assertEquals("mainnet", block.getNetworkId());
        assertEquals("PoW", block.getConsensusAlgorithm());
        assertEquals("1.0", block.getVersion());
        assertEquals("pending", block.getStatus());
    }
    
    @Test
    void testBlockValidation() {
        assertTrue(block.validate());
        
        // Test invalid block
        Block invalidBlock = new Block("0", "Invalid Block");
        invalidBlock.setNonce(-1);
        invalidBlock.setHeight(-1);
        invalidBlock.setDifficulty(-1);
        invalidBlock.setMinerAddress("");
        invalidBlock.setNetworkId("");
        invalidBlock.setConsensusAlgorithm("");
        invalidBlock.setVersion("");
        invalidBlock.setStatus("");
        assertFalse(invalidBlock.validate());
    }
    
    @Test
    void testBlockHashing() {
        String initialHash = block.getHash();
        block.setNonce(1);
        block.calculateHash();
        assertNotEquals(initialHash, block.getHash());
    }
    
    @Test
    void testBlockTimestamp() {
        long timestamp = block.getTimestamp();
        assertTrue(timestamp > 0);
        assertTrue(System.currentTimeMillis() - timestamp < 1000); // Should be within 1 second
    }
    
    @Test
    void testBlockTransactionManagement() {
        // Test adding transactions
        Transaction transaction1 = new Transaction("miner1", "address1", BigDecimal.valueOf(100));
        Transaction transaction2 = new Transaction("miner1", "address2", BigDecimal.valueOf(50));
        
        block.addTransaction(transaction1);
        block.addTransaction(transaction2);
        
        assertEquals(2, block.getTransactions().size());
        assertTrue(block.getTransactions().contains(transaction1));
        assertTrue(block.getTransactions().contains(transaction2));
    }
    
    @Test
    void testBlockAuditFields() {
        assertNotNull(block.getCreationDate());
        assertNotNull(block.getLastModifiedDate());
        assertTrue(block.getCreationDate().isBefore(block.getLastModifiedDate()));
    }
}
