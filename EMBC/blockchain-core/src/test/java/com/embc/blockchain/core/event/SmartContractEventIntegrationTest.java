package com.embc.blockchain.core.event;

import com.embc.blockchain.core.dto.SmartContractEventDTO;
import com.embc.blockchain.core.event.listener.SecurityEventListener;
import com.embc.blockchain.core.event.listener.TransactionEventListener;
import com.embc.blockchain.core.model.SmartContractEvent;
import com.embc.blockchain.core.repository.SmartContractEventRepository;
import com.embc.blockchain.core.service.BlockchainService;
import com.embc.blockchain.core.service.SmartContractService;
import com.embc.blockchain.monitoring.MonitoringService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
@ActiveProfiles("test")
class SmartContractEventIntegrationTest {
    
    @Autowired
    private SmartContractEventRepository eventRepository;
    
    @Autowired
    private BlockchainService blockchainService;
    
    @Autowired
    private SmartContractService smartContractService;
    
    @Autowired
    private MonitoringService monitoringService;
    
    @Autowired
    private TransactionEventListener transactionListener;
    
    @Autowired
    private SecurityEventListener securityListener;
    
    private SmartContractEventDTO event;
    
    @BeforeEach
    void setUp() {
        event = SmartContractEventUtils.createEventDTO(
            "contract_123",
            "test_event",
            "transaction_executed",
            SmartContractEventUtils.createDefaultParameters(),
            "tx_123",
            "block_123",
            1,
            "mainnet"
        );
        
        Map<String, String> params = event.getParameters();
        params.put("transactionId", "tx_123");
        params.put("fromAddress", "address1");
        params.put("toAddress", "address2");
        params.put("amount", "100");
    }
    
    @Test
    void testEventPersistence() {
        SmartContractEvent savedEvent = eventRepository.save(
            SmartContractEventUtils.createEvent(
                event.getContractAddress(),
                event.getEventName(),
                event.getTopic(),
                event.getParameters(),
                event.getTransactionHash(),
                event.getBlockHash(),
                event.getBlockNumber(),
                event.getNetworkId()
            )
        );
        
        assertNotNull(savedEvent.getId());
        assertNotNull(savedEvent.getCreationDate());
        assertNotNull(savedEvent.getLastModifiedDate());
    }
    
    @Test
    void testTransactionEventFlow() {
        // Emit transaction event
        SmartContractEventDTO emittedEvent = blockchainService.emitEvent(
            event.getContractAddress(),
            event.getEventName(),
            event.getTopic(),
            event.getParameters(),
            event.getTransactionHash(),
            event.getBlockHash(),
            event.getBlockNumber(),
            event.getNetworkId()
        );
        
        // Verify event was processed
        assertNotNull(emittedEvent.getId());
        
        // Verify transaction status update
        String status = blockchainService.getTransactionStatus("tx_123");
        assertEquals("completed", status);
        
        // Verify balance updates
        double fromBalance = blockchainService.getBalance("address1");
        double toBalance = blockchainService.getBalance("address2");
        
        assertEquals(-100.0, fromBalance, 0.001);
        assertEquals(100.0, toBalance, 0.001);
    }
    
    @Test
    void testSecurityEventFlow() {
        // Create security event
        Map<String, String> params = new HashMap<>();
        params.put("eventType", "double_spend");
        params.put("transactionId", "tx_123");
        params.put("amount", "100");
        
        SmartContractEventDTO securityEvent = SmartContractEventUtils.createEventDTO(
            "contract_123",
            "security_event",
            "security_event",
            params,
            "tx_123",
            "block_123",
            1,
            "mainnet"
        );
        
        // Emit security event
        blockchainService.emitEvent(
            securityEvent.getContractAddress(),
            securityEvent.getEventName(),
            securityEvent.getTopic(),
            securityEvent.getParameters(),
            securityEvent.getTransactionHash(),
            securityEvent.getBlockHash(),
            securityEvent.getBlockNumber(),
            securityEvent.getNetworkId()
        );
        
        // Verify security flags
        assertTrue(smartContractService.isDoubleSpendDetected("tx_123"));
        
        // Verify monitoring
        assertTrue(monitoringService.hasRecordedSecurityEvent());
    }
    
    @Test
    void testEventValidation() {
        // Test with invalid parameters
        event.setParameters(new HashMap<>());
        
        assertThrows(IllegalArgumentException.class, () -> {
            SmartContractEventUtils.validateEvent(event);
        });
        
        // Test with invalid contract address
        event.setContractAddress("");
        
        assertThrows(IllegalArgumentException.class, () -> {
            SmartContractEventUtils.validateEvent(event);
        });
    }
    
    @Test
    void testDuplicateEvents() {
        SmartContractEventDTO event1 = SmartContractEventUtils.createEventDTO(
            "contract_123",
            "test_event",
            "transaction_executed",
            SmartContractEventUtils.createDefaultParameters(),
            "tx_123",
            "block_123",
            1,
            "mainnet"
        );
        
        SmartContractEventDTO event2 = SmartContractEventUtils.createEventDTO(
            "contract_123",
            "test_event",
            "transaction_executed",
            SmartContractEventUtils.createDefaultParameters(),
            "tx_123",
            "block_123",
            1,
            "mainnet"
        );
        
        assertTrue(SmartContractEventUtils.isDuplicateEvent(event1, event2));
    }
}
