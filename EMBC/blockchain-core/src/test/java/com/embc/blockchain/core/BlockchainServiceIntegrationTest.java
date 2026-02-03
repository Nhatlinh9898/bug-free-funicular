package com.embc.blockchain.core;

import com.embc.blockchain.core.dto.BlockDTO;
import com.embc.blockchain.core.dto.TransactionDTO;
import com.embc.blockchain.core.model.Block;
import com.embc.blockchain.core.model.Transaction;
import com.embc.blockchain.core.service.BlockchainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest
public class BlockchainServiceIntegrationTest {
    
    @Autowired
    private BlockchainService blockchainService;
    
    private BlockDTO blockDTO;
    private TransactionDTO transactionDTO;
    
    @BeforeEach
    void setUp() {
        blockDTO = new BlockDTO();
        blockDTO.setPreviousHash("0");
        blockDTO.setData("Test Block");
        blockDTO.setHeight(1);
        blockDTO.setMinerAddress("miner1");
        blockDTO.setNetworkId("mainnet");
        blockDTO.setConsensusAlgorithm("PoW");
        blockDTO.setVersion("1.0");
        
        transactionDTO = new TransactionDTO();
        transactionDTO.setFromAddress("miner1");
        transactionDTO.setToAddress("address1");
        transactionDTO.setAmount(BigDecimal.valueOf(100));
        transactionDTO.setAssetType("EMBC");
        transactionDTO.setNetworkId("mainnet");
        transactionDTO.setTransactionType("transfer");
        transactionDTO.setVersion("1.0");
        transactionDTO.setFee("0.01");
    }
    
    @Test
    void testCompleteBlockchainFlow() {
        // Create and add block
        BlockDTO block = blockchainService.addBlock(blockDTO);
        assertNotNull(block);
        assertNotNull(block.getHash());
        assertEquals("Test Block", block.getData());
        assertEquals(1, block.getHeight());
        
        // Create and add transaction
        TransactionDTO transaction = blockchainService.addTransaction(transactionDTO);
        assertNotNull(transaction);
        assertNotNull(transaction.getId());
        assertEquals("miner1", transaction.getFromAddress());
        assertEquals(BigDecimal.valueOf(100), transaction.getAmount());
        
        // Get all blocks
        List<BlockDTO> blocks = blockchainService.getAllBlocks();
        assertNotNull(blocks);
        assertFalse(blocks.isEmpty());
        assertEquals(1, blocks.size());
        
        // Get block by hash
        BlockDTO retrievedBlock = blockchainService.getBlockByHash(block.getHash());
        assertNotNull(retrievedBlock);
        assertEquals(block.getHash(), retrievedBlock.getHash());
        
        // Get all transactions
        List<TransactionDTO> transactions = blockchainService.getAllTransactions();
        assertNotNull(transactions);
        assertFalse(transactions.isEmpty());
        assertEquals(1, transactions.size());
        
        // Validate block
        assertTrue(blockchainService.validateBlock(block.getHash()));
        
        // Validate transaction
        assertTrue(blockchainService.validateTransaction(transaction.getId()));
        
        // Get blockchain height
        long height = blockchainService.getBlockchainHeight();
        assertEquals(1, height);
    }
    
    @Test
    void testMultipleBlocksAndTransactions() {
        // Create multiple blocks
        for (int i = 1; i <= 3; i++) {
            BlockDTO block = new BlockDTO();
            block.setPreviousHash(i == 1 ? "0" : "hash" + (i - 1));
            block.setData("Block " + i);
            block.setHeight(i);
            block.setMinerAddress("miner" + i);
            
            BlockDTO result = blockchainService.addBlock(block);
            assertNotNull(result);
            assertNotNull(result.getHash());
        }
        
        // Create multiple transactions
        for (int i = 1; i <= 5; i++) {
            TransactionDTO tx = new TransactionDTO();
            tx.setFromAddress("miner1");
            tx.setToAddress("address" + i);
            tx.setAmount(BigDecimal.valueOf(100 + i));
            
            TransactionDTO result = blockchainService.addTransaction(tx);
            assertNotNull(result);
            assertNotNull(result.getId());
        }
        
        // Verify blocks
        List<BlockDTO> blocks = blockchainService.getAllBlocks();
        assertNotNull(blocks);
        assertEquals(3, blocks.size());
        
        // Verify transactions
        List<TransactionDTO> transactions = blockchainService.getAllTransactions();
        assertNotNull(transactions);
        assertEquals(5, transactions.size());
        
        // Verify blockchain height
        long height = blockchainService.getBlockchainHeight();
        assertEquals(3, height);
    }
    
    @Test
    void testBlockValidationFailure() {
        // Create invalid block
        BlockDTO invalidBlock = new BlockDTO();
        invalidBlock.setPreviousHash(null);
        invalidBlock.setData(null);
        invalidBlock.setHeight(-1);
        
        BlockDTO result = blockchainService.addBlock(invalidBlock);
        assertNotNull(result);
        assertFalse(blockchainService.validateBlock(result.getHash()));
    }
    
    @Test
    void testTransactionValidationFailure() {
        // Create invalid transaction
        TransactionDTO invalidTx = new TransactionDTO();
        invalidTx.setFromAddress(null);
        invalidTx.setToAddress(null);
        invalidTx.setAmount(BigDecimal.ZERO);
        
        TransactionDTO result = blockchainService.addTransaction(invalidTx);
        assertNotNull(result);
        assertFalse(blockchainService.validateTransaction(result.getId()));
    }
    
    @Test
    void testBlockAndTransactionRelationship() {
        // Create block
        BlockDTO block = blockchainService.addBlock(blockDTO);
        assertNotNull(block);
        
        // Create transaction and add to block
        TransactionDTO transaction = blockchainService.addTransaction(transactionDTO);
        assertNotNull(transaction);
        
        // Verify relationship
        BlockDTO retrievedBlock = blockchainService.getBlockByHash(block.getHash());
        assertNotNull(retrievedBlock);
        
        List<TransactionDTO> blockTransactions = blockchainService.getAllTransactions();
        assertNotNull(blockTransactions);
        assertTrue(blockTransactions.contains(transaction));
    }
}
