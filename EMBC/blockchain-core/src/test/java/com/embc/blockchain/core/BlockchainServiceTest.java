package com.embc.blockchain.core;

import com.embc.blockchain.core.dto.BlockDTO;
import com.embc.blockchain.core.dto.TransactionDTO;
import com.embc.blockchain.core.model.Block;
import com.embc.blockchain.core.model.Transaction;
import com.embc.blockchain.core.repository.BlockchainRepository;
import com.embc.blockchain.core.service.BlockchainService;
import com.embc.blockchain.monitoring.MonitoringService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
class BlockchainServiceTest {
    
    @Mock
    private BlockchainRepository blockchainRepository;
    
    @Mock
    private MonitoringService monitoringService;
    
    @InjectMocks
    private BlockchainService blockchainService;
    
    private Block block;
    private Transaction transaction;
    private BlockDTO blockDTO;
    private TransactionDTO transactionDTO;
    
    @BeforeEach
    void setUp() {
        block = new Block("0", "Test Block");
        block.setHeight(1);
        block.setHash("testHash");
        
        transaction = new Transaction("miner1", "address1", BigDecimal.valueOf(100));
        transaction.setId("testTx");
        
        blockDTO = new BlockDTO();
        blockDTO.setPreviousHash("0");
        blockDTO.setData("Test Block");
        blockDTO.setHeight(1);
        
        transactionDTO = new TransactionDTO();
        transactionDTO.setFromAddress("miner1");
        transactionDTO.setToAddress("address1");
        transactionDTO.setAmount(BigDecimal.valueOf(100));
    }
    
    @Test
    void testAddBlock() {
        when(blockchainRepository.save(any(Block.class))).thenReturn(block);
        
        BlockDTO result = blockchainService.addBlock(blockDTO);
        
        assertNotNull(result);
        assertEquals("testHash", result.getHash());
        verify(blockchainRepository, times(1)).save(any(Block.class));
        verify(monitoringService, times(1)).recordBlockTime(anyLong());
    }
    
    @Test
    void testAddTransaction() {
        when(blockchainRepository.save(any(Block.class))).thenReturn(block);
        
        TransactionDTO result = blockchainService.addTransaction(transactionDTO);
        
        assertNotNull(result);
        assertEquals("testTx", result.getId());
        verify(blockchainRepository, times(1)).save(any(Block.class));
        verify(monitoringService, times(1)).recordTransactionTime(anyLong());
    }
    
    @Test
    void testGetAllBlocks() {
        List<Block> blocks = new ArrayList<>();
        blocks.add(block);
        when(blockchainRepository.findAll()).thenReturn(blocks);
        
        List<BlockDTO> result = blockchainService.getAllBlocks();
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("testHash", result.get(0).getHash());
    }
    
    @Test
    void testGetBlockByHash() {
        when(blockchainRepository.findByHash("testHash")).thenReturn(Optional.of(block));
        
        BlockDTO result = blockchainService.getBlockByHash("testHash");
        
        assertNotNull(result);
        assertEquals("testHash", result.getHash());
    }
    
    @Test
    void testGetAllTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        transactions.add(transaction);
        when(blockchainRepository.findTransactionsByAddress(anyString())).thenReturn(transactions);
        
        List<TransactionDTO> result = blockchainService.getAllTransactions();
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("testTx", result.get(0).getId());
    }
    
    @Test
    void testValidateBlock() {
        when(blockchainRepository.findByHash("testHash")).thenReturn(Optional.of(block));
        
        boolean result = blockchainService.validateBlock("testHash");
        
        assertTrue(result);
    }
    
    @Test
    void testValidateTransaction() {
        when(blockchainRepository.findTransactionById("testTx")).thenReturn(Optional.of(transaction));
        
        boolean result = blockchainService.validateTransaction("testTx");
        
        assertTrue(result);
    }
    
    @Test
    void testGetBlockchainHeight() {
        when(blockchainRepository.findMaxHeight()).thenReturn(Optional.of(1));
        
        long height = blockchainService.getBlockchainHeight();
        
        assertEquals(1, height);
    }
}
