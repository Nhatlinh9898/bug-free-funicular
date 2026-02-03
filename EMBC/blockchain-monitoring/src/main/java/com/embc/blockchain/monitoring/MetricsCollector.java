package com.embc.blockchain.monitoring;

import com.embc.blockchain.core.Block;
import com.embc.blockchain.core.Transaction;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.lang.management.OperatingSystemMXBean;
import java.lang.management.RuntimeMXBean;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class MetricsCollector {
    
    private final MonitoringService monitoringService;
    
    @Scheduled(fixedRate = 5000)
    public void collectSystemMetrics() {
        // Collect CPU usage
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
        double cpuLoad = osBean.getSystemCpuLoad();
        monitoringService.recordCpuUsage(cpuLoad);
        
        // Collect memory usage
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
        monitoringService.recordMemoryUsage(heapUsage.getUsed());
        
        // Collect disk usage
        Runtime runtime = Runtime.getRuntime();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;
        monitoringService.recordDiskUsage(usedMemory);
        
        // Collect JVM uptime
        RuntimeMXBean runtimeBean = ManagementFactory.getRuntimeMXBean();
        long uptime = runtimeBean.getUptime();
        monitoringService.recordNetworkUsage(uptime);
    }
    
    public void collectBlockMetrics(Block block) {
        long blockTime = System.currentTimeMillis() - block.getTimestamp();
        monitoringService.recordBlockTime(blockTime);
        monitoringService.recordBlockHeight(block.getHeight());
    }
    
    public void collectTransactionMetrics(Transaction transaction) {
        long transactionTime = System.currentTimeMillis() - transaction.getTimestamp();
        monitoringService.recordTransactionTime(transactionTime);
        monitoringService.recordTransactionCount(1); // Increment transaction count
    }
    
    public void collectNodeMetrics(String nodeId, long latency) {
        monitoringService.recordNodeLatency(nodeId, latency);
        monitoringService.recordActiveNodes(1); // Increment active nodes
    }
    
    public void collectNetworkMetrics(long latency) {
        monitoringService.recordNetworkLatency(latency);
    }
    
    public void collectStorageMetrics(long latency) {
        monitoringService.recordStorageLatency(latency);
    }
    
    public void collectConsensusMetrics(long time) {
        monitoringService.recordConsensusTime(time);
    }
}
