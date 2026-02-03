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

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class SmartContractEventFilterPerformanceTest {
    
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
    void testFilterChainPerformance() {
        Map<String, String> params = new HashMap<>();
        params.put("fromAddress", "test_address_1");
        params.put("toAddress", "test_address_2");
        params.put("gasUsed", "500000");
        params.put("amount", "50000.0");
        params.put("type", "transfer");
        
        SmartContractEventDTO event = createTestEvent(params);
        
        // Warm up
        for (int i = 0; i < 1000; i++) {
            filterChain.filterEvent(event);
        }
        
        // Measure performance
        Instant start = Instant.now();
        
        for (int i = 0; i < 10000; i++) {
            filterChain.filterEvent(event);
        }
        
        Duration duration = Duration.between(start, Instant.now());
        long averageTime = duration.toNanos() / 10000;
        
        System.out.println("Average filter chain time: " + 
            TimeUnit.NANOSECONDS.toMicros(averageTime) + " μs");
        
        assertTrue(averageTime < 1000000); // Should take less than 1ms per event
    }
    
    @Test
    void testParallelFiltering() throws InterruptedException {
        Map<String, String> params = new HashMap<>();
        params.put("fromAddress", "test_address_1");
        params.put("toAddress", "test_address_2");
        params.put("gasUsed", "500000");
        params.put("amount", "50000.0");
        params.put("type", "transfer");
        
        SmartContractEventDTO event = createTestEvent(params);
        
        int threadCount = 10;
        int iterations = 1000;
        
        Thread[] threads = new Thread[threadCount];
        CountDownLatch latch = new CountDownLatch(threadCount);
        
        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() -> {
                try {
                    for (int j = 0; j < iterations; j++) {
                        filterChain.filterEvent(event);
                    }
                } finally {
                    latch.countDown();
                }
            });
            threads[i].start();
        }
        
        Instant start = Instant.now();
        latch.await();
        Duration duration = Duration.between(start, Instant.now());
        
        long totalEvents = threadCount * iterations;
        double eventsPerSecond = totalEvents / duration.toSeconds();
        
        System.out.println("Events per second: " + eventsPerSecond);
        
        assertTrue(eventsPerSecond > 1000); // Should handle more than 1000 events per second
    }
    
    @Test
    void testFilterChainMemoryUsage() {
        Map<String, String> params = new HashMap<>();
        params.put("fromAddress", "test_address_1");
        params.put("toAddress", "test_address_2");
        params.put("gasUsed", "500000");
        params.put("amount", "50000.0");
        params.put("type", "transfer");
        
        SmartContractEventDTO event = createTestEvent(params);
        
        // Warm up
        for (int i = 0; i < 1000; i++) {
            filterChain.filterEvent(event);
        }
        
        // Get initial memory usage
        Runtime runtime = Runtime.getRuntime();
        long initialMemory = runtime.totalMemory() - runtime.freeMemory();
        
        // Process large number of events
        for (int i = 0; i < 100000; i++) {
            filterChain.filterEvent(event);
        }
        
        // Get final memory usage
        long finalMemory = runtime.totalMemory() - runtime.freeMemory();
        
        System.out.println("Memory usage increase: " + 
            (finalMemory - initialMemory) / (1024 * 1024) + " MB");
        
        assertTrue((finalMemory - initialMemory) < 1024 * 1024 * 100); // Should use less than 100MB
    }
}
