package com.embc.blockchain.monitoring;

import com.embc.blockchain.core.Block;
import com.embc.blockchain.core.Transaction;

public interface Metrics {
    void recordBlockTime(long time);
    void recordTransactionTime(long time);
    void recordNodeLatency(String nodeId, long latency);
    void recordBlockValidationTime(long time);
    void recordTransactionValidationTime(long time);
    void recordNetworkLatency(long latency);
    void recordStorageLatency(long latency);
    void recordConsensusTime(long time);
    void recordBlockHeight(long height);
    void recordTransactionCount(int count);
    void recordActiveNodes(int count);
    void recordMemoryUsage(long memory);
    void recordCpuUsage(double cpu);
    void recordDiskUsage(long disk);
    void recordNetworkUsage(long bytes);
}
