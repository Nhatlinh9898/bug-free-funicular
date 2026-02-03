package com.embc.blockchain.monitoring;

import com.embc.blockchain.core.Block;
import com.embc.blockchain.core.Transaction;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
public class MonitoringService implements Metrics {
    
    private final Map<String, Long> nodeLatencies;
    private final AtomicLong blockTime;
    private final AtomicLong transactionTime;
    private final AtomicLong blockValidationTime;
    private final AtomicLong transactionValidationTime;
    private final AtomicLong networkLatency;
    private final AtomicLong storageLatency;
    private final AtomicLong consensusTime;
    private final AtomicLong blockHeight;
    private final AtomicLong transactionCount;
    private final AtomicLong activeNodes;
    private final AtomicLong memoryUsage;
    private final AtomicLong cpuUsage;
    private final AtomicLong diskUsage;
    private final AtomicLong networkUsage;
    
    public MonitoringService() {
        nodeLatencies = new ConcurrentHashMap<>();
        blockTime = new AtomicLong(0);
        transactionTime = new AtomicLong(0);
        blockValidationTime = new AtomicLong(0);
        transactionValidationTime = new AtomicLong(0);
        networkLatency = new AtomicLong(0);
        storageLatency = new AtomicLong(0);
        consensusTime = new AtomicLong(0);
        blockHeight = new AtomicLong(0);
        transactionCount = new AtomicLong(0);
        activeNodes = new AtomicLong(0);
        memoryUsage = new AtomicLong(0);
        cpuUsage = new AtomicLong(0);
        diskUsage = new AtomicLong(0);
        networkUsage = new AtomicLong(0);
    }

    @Override
    public void recordBlockTime(long time) {
        blockTime.set(time);
    }

    @Override
    public void recordTransactionTime(long time) {
        transactionTime.set(time);
    }

    @Override
    public void recordNodeLatency(String nodeId, long latency) {
        nodeLatencies.put(nodeId, latency);
    }

    @Override
    public void recordBlockValidationTime(long time) {
        blockValidationTime.set(time);
    }

    @Override
    public void recordTransactionValidationTime(long time) {
        transactionValidationTime.set(time);
    }

    @Override
    public void recordNetworkLatency(long latency) {
        networkLatency.set(latency);
    }

    @Override
    public void recordStorageLatency(long latency) {
        storageLatency.set(latency);
    }

    @Override
    public void recordConsensusTime(long time) {
        consensusTime.set(time);
    }

    @Override
    public void recordBlockHeight(long height) {
        blockHeight.set(height);
    }

    @Override
    public void recordTransactionCount(int count) {
        transactionCount.set(count);
    }

    @Override
    public void recordActiveNodes(int count) {
        activeNodes.set(count);
    }

    @Override
    public void recordMemoryUsage(long memory) {
        memoryUsage.set(memory);
    }

    @Override
    public void recordCpuUsage(double cpu) {
        cpuUsage.set((long) (cpu * 100));
    }

    @Override
    public void recordDiskUsage(long disk) {
        diskUsage.set(disk);
    }

    @Override
    public void recordNetworkUsage(long bytes) {
        networkUsage.set(bytes);
    }

    @Scheduled(fixedRate = 60000)
    public void reportMetrics() {
        System.out.println("\nBlockchain Metrics Report - " + Instant.now());
        System.out.println("Block Time: " + blockTime.get() + "ms");
        System.out.println("Transaction Time: " + transactionTime.get() + "ms");
        System.out.println("Block Height: " + blockHeight.get());
        System.out.println("Transaction Count: " + transactionCount.get());
        System.out.println("Active Nodes: " + activeNodes.get());
        System.out.println("Memory Usage: " + memoryUsage.get() + " bytes");
        System.out.println("CPU Usage: " + cpuUsage.get() + "%");
        System.out.println("Disk Usage: " + diskUsage.get() + " bytes");
        System.out.println("Network Usage: " + networkUsage.get() + " bytes");
        
        if (!nodeLatencies.isEmpty()) {
            System.out.println("\nNode Latencies:");
            nodeLatencies.forEach((node, latency) -> 
                System.out.println("Node " + node + ": " + latency + "ms")
            );
        }
    }
}
