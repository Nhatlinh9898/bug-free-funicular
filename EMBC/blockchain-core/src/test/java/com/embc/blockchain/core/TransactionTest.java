package com.embc.blockchain.core;

import com.embc.blockchain.core.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
class TransactionTest {
    
    private Transaction transaction;
    
    @BeforeEach
    void setUp() {
        transaction = new Transaction("miner1", "address1", BigDecimal.valueOf(100));
        transaction.setAssetType("EMBC");
        transaction.setNetworkId("mainnet");
        transaction.setTransactionType("transfer");
        transaction.setVersion("1.0");
        transaction.setFee("0.01");
        transaction.setMemo("Test transaction");
        transaction.sign("privateKey");
    }
    
    @Test
    void testTransactionCreation() {
        assertNotNull(transaction.getId());
        assertEquals("miner1", transaction.getFromAddress());
        assertEquals("address1", transaction.getToAddress());
        assertEquals(BigDecimal.valueOf(100), transaction.getAmount());
        assertEquals("EMBC", transaction.getAssetType());
        assertEquals("mainnet", transaction.getNetworkId());
        assertEquals("transfer", transaction.getTransactionType());
        assertEquals("1.0", transaction.getVersion());
        assertEquals("0.01", transaction.getFee());
        assertEquals("Test transaction", transaction.getMemo());
    }
    
    @Test
    void testTransactionValidation() {
        assertTrue(transaction.verify());
        
        // Test invalid transaction
        Transaction invalidTx = new Transaction("") {
            @Override
            public void sign(String privateKey) {
                // Do nothing
            }
        };
        invalidTx.setToAddress("");
        invalidTx.setAmount(BigDecimal.ZERO);
        invalidTx.setAssetType("");
        invalidTx.setNetworkId("");
        invalidTx.setTransactionType("");
        invalidTx.setVersion("");
        invalidTx.setFee("");
        assertFalse(invalidTx.verify());
    }
    
    @Test
    void testTransactionSigning() {
        assertNotNull(transaction.getSignature());
        assertTrue(transaction.getSignature().length() > 0);
    }
    
    @Test
    void testTransactionMetadata() {
        transaction.setMetadata("{"metadata": "test"}");
        assertEquals("{"metadata": "test"}", transaction.getMetadata());
    }
    
    @Test
    void testTransactionTags() {
        transaction.getTags().add("test");
        transaction.getTags().add("transfer");
        assertEquals(2, transaction.getTags().size());
        assertTrue(transaction.getTags().contains("test"));
        assertTrue(transaction.getTags().contains("transfer"));
    }
    
    @Test
    void testTransactionAuditFields() {
        assertNotNull(transaction.getCreationDate());
        assertNotNull(transaction.getLastModifiedDate());
        assertTrue(transaction.getCreationDate().isBefore(transaction.getLastModifiedDate()));
    }
    
    @Test
    void testTransactionBlockRelationship() {
        Block block = new Block("0", "Genesis Block");
        block.setHeight(0);
        block.setHash("genesis");
        
        transaction.setBlock(block);
        assertEquals("genesis", transaction.getBlockHash());
        assertEquals(0, transaction.getBlockHeight());
    }
}
