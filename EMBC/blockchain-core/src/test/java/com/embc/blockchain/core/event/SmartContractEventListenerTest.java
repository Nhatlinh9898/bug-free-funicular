package com.embc.blockchain.core.event;

import com.embc.blockchain.core.dto.SmartContractEventDTO;
import com.embc.blockchain.core.event.listener.ContractDeploymentEventListener;
import com.embc.blockchain.core.event.listener.TransactionEventListener;
import com.embc.blockchain.core.service.BlockchainService;
import com.embc.blockchain.monitoring.MonitoringService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
class SmartContractEventListenerTest {
    
    @Mock
    private BlockchainService blockchainService;
    
    @Mock
    private MonitoringService monitoringService;
    
    @InjectMocks
    private TransactionEventListener transactionListener;
    
    @InjectMocks
    private ContractDeploymentEventListener deploymentListener;
    
    private SmartContractEventDTO event;
    
    @BeforeEach
    void setUp() {
        event = new SmartContractEventDTO();
        event.setContractAddress("contract_123");
        event.setEventName("test_event");
        event.setTopic("transaction_executed");
        event.setTransactionHash("tx_123");
        event.setBlockHash("block_123");
        event.setBlockNumber(1);
        event.setNetworkId("mainnet");
        event.setCreationDate(Instant.now());
        
        Map<String, String> params = new HashMap<>();
        params.put("transactionId", "tx_123");
        params.put("fromAddress", "address1");
        params.put("toAddress", "address2");
        params.put("amount", "100");
        event.setParameters(params);
    }
    
    @Test
    void testTransactionEventListener() {
        // Test event handling
        transactionListener.onEvent(event);
        
        // Verify service calls
        verify(blockchainService, times(1)).updateTransactionStatus(
            eq("tx_123"),
            eq("completed")
        );
        verify(blockchainService, times(1)).updateBalance(
            eq("address1"),
            eq(-100.0)
        );
        verify(blockchainService, times(1)).updateBalance(
            eq("address2"),
            eq(100.0)
        );
        
        // Verify monitoring
        verify(monitoringService, times(1)).recordTransactionSuccess();
        verify(monitoringService, times(1)).recordTransactionLatency(anyLong());
    }
    
    @Test
    void testContractDeploymentEventListener() {
        // Change event topic for deployment test
        event.setTopic("contract_deployed");
        Map<String, String> params = new HashMap<>();
        params.put("contractAddress", "contract_123");
        params.put("creatorAddress", "address1");
        params.put("networkId", "mainnet");
        event.setParameters(params);
        
        // Test deployment event
        deploymentListener.onEvent(event);
        
        // Verify service calls
        verify(smartContractService, times(1)).registerContract(
            eq("contract_123"),
            eq("address1"),
            eq("mainnet")
        );
        
        // Verify monitoring
        verify(monitoringService, times(1)).recordContractDeployment();
        verify(monitoringService, times(1)).recordContractCount(1);
    }
    
    @Test
    void testTopicHandling() {
        // Test transaction topic
        assertTrue(transactionListener.canHandle(event));
        assertFalse(deploymentListener.canHandle(event));
        
        // Test deployment topic
        event.setTopic("contract_deployed");
        assertFalse(transactionListener.canHandle(event));
        assertTrue(deploymentListener.canHandle(event));
    }
    
    @Test
    void testErrorHandling() {
        // Test with missing parameters
        event.setParameters(new HashMap<>());
        assertThrows(Exception.class, () -> transactionListener.onEvent(event));
        
        // Verify monitoring
        verify(monitoringService, times(1)).recordTransactionFailure();
    }
    
    @Test
    void testMonitoring() {
        // Test monitoring integration
        transactionListener.onEvent(event);
        
        // Verify monitoring calls
        verify(monitoringService, times(1)).recordEventListenerTime(
            anyLong(),
            eq("transaction_executed")
        );
    }
}
