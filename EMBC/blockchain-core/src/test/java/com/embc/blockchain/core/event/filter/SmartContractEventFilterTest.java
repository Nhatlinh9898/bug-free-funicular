package com.embc.blockchain.core.event.filter;

import com.embc.blockchain.core.dto.SmartContractEventDTO;
import com.embc.blockchain.core.event.filter.impl.AddressWhitelistFilter;
import com.embc.blockchain.core.event.filter.impl.GasLimitFilter;
import com.embc.blockchain.core.event.filter.impl.TransactionAmountFilter;
import com.embc.blockchain.core.event.filter.impl.TimeWindowFilter;
import com.embc.blockchain.core.event.filter.impl.RateLimitFilter;
import com.embc.blockchain.core.event.filter.impl.TransactionTypeFilter;
import com.embc.blockchain.core.event.filter.impl.ContractInteractionFilter;
import com.embc.blockchain.core.event.filter.chain.EventFilterChain;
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
class SmartContractEventFilterTest {
    
    @Autowired
    private AddressWhitelistFilter whitelistFilter;
    
    @Autowired
    private GasLimitFilter gasLimitFilter;
    
    @Autowired
    private TransactionAmountFilter amountFilter;
    
    @Autowired
    private TimeWindowFilter timeWindowFilter;
    
    @Autowired
    private RateLimitFilter rateLimitFilter;
    
    @Autowired
    private TransactionTypeFilter typeFilter;
    
    @Autowired
    private ContractInteractionFilter contractFilter;
    
    @Autowired
    private EventFilterChain filterChain;
    
    private SmartContractEventDTO createTestEvent(Map<String, String> params) {
        SmartContractEventDTO event = new SmartContractEventDTO();
        event.setContractAddress("test_contract_1");
        event.setEventName("test_event");
        event.setTopic("test_topic");
        event.setTransactionHash("tx_123");
        event.setBlockHash("block_123");
        event.setBlockNumber(1);
        event.setNetworkId("testnet");
        event.setCreationDate(Instant.now());
        event.setParameters(params);
        return event;
    }
    
    @Test
    void testAddressWhitelistFilter() {
        Map<String, String> params = new HashMap<>();
        params.put("fromAddress", "test_address_1");
        params.put("toAddress", "test_address_2");
        
        SmartContractEventDTO event = createTestEvent(params);
        assertFalse(whitelistFilter.shouldFilter(event));
        
        params.put("fromAddress", "unknown_address");
        assertTrue(whitelistFilter.shouldFilter(event));
    }
    
    @Test
    void testGasLimitFilter() {
        Map<String, String> params = new HashMap<>();
        params.put("gasUsed", "500000");
        
        SmartContractEventDTO event = createTestEvent(params);
        assertFalse(gasLimitFilter.shouldFilter(event));
        
        params.put("gasUsed", "1500000");
        assertTrue(gasLimitFilter.shouldFilter(event));
    }
    
    @Test
    void testTransactionAmountFilter() {
        Map<String, String> params = new HashMap<>();
        params.put("amount", "50000.0");
        
        SmartContractEventDTO event = createTestEvent(params);
        assertFalse(amountFilter.shouldFilter(event));
        
        params.put("amount", "150000.0");
        assertTrue(amountFilter.shouldFilter(event));
    }
    
    @Test
    void testTimeWindowFilter() {
        Map<String, String> params = new HashMap<>();
        params.put("fromAddress", "test_address_1");
        params.put("toAddress", "test_address_2");
        
        SmartContractEventDTO event1 = createTestEvent(params);
        assertFalse(timeWindowFilter.shouldFilter(event1));
        
        SmartContractEventDTO event2 = createTestEvent(params);
        assertTrue(timeWindowFilter.shouldFilter(event2));
    }
    
    @Test
    void testRateLimitFilter() {
        Map<String, String> params = new HashMap<>();
        params.put("address", "test_address_1");
        
        SmartContractEventDTO event = createTestEvent(params);
        
        // First 10 events should pass
        for (int i = 0; i < 10; i++) {
            assertFalse(rateLimitFilter.shouldFilter(event));
        }
        
        // 11th event should be filtered
        assertTrue(rateLimitFilter.shouldFilter(event));
    }
    
    @Test
    void testTransactionTypeFilter() {
        Map<String, String> params = new HashMap<>();
        params.put("type", "transfer");
        
        SmartContractEventDTO event = createTestEvent(params);
        assertFalse(typeFilter.shouldFilter(event));
        
        params.put("type", "unknown_type");
        assertTrue(typeFilter.shouldFilter(event));
    }
    
    @Test
    void testContractInteractionFilter() {
        Map<String, String> params = new HashMap<>();
        params.put("contractAddress", "test_contract_1");
        params.put("functionName", "transfer");
        
        SmartContractEventDTO event = createTestEvent(params);
        assertFalse(contractFilter.shouldFilter(event));
        
        params.put("contractAddress", "unknown_contract");
        assertTrue(contractFilter.shouldFilter(event));
    }
    
    @Test
    void testFilterChain() {
        Map<String, String> params = new HashMap<>();
        params.put("fromAddress", "test_address_1");
        params.put("toAddress", "test_address_2");
        params.put("gasUsed", "500000");
        params.put("amount", "50000.0");
        params.put("type", "transfer");
        
        SmartContractEventDTO event = createTestEvent(params);
        assertFalse(filterChain.filterEvent(event));
        
        // Modify one parameter to make it fail
        params.put("amount", "150000.0");
        assertTrue(filterChain.filterEvent(event));
    }
}
