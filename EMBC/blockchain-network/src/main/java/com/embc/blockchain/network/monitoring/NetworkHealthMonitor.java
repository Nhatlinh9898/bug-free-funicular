package com.embc.blockchain.network.monitoring;

import com.embc.blockchain.network.Node;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
public class NetworkHealthMonitor {
    
    private final Map<String, NetworkNodeStatus> nodeStatuses = 
        new ConcurrentHashMap<>();
    
    private final Map<String, AtomicInteger> connectionAttempts = 
        new ConcurrentHashMap<>();
    
    private final Map<String, AtomicInteger> failedConnections = 
        new ConcurrentHashMap<>();
    
    private final Map<String, Long> lastConnectionTimes = 
        new ConcurrentHashMap<>();
    
    private final long MAX_CONNECTION_ATTEMPTS = 5;
    private final long CONNECTION_TIMEOUT_MS = 5000;
    
    public void monitorNode(Node node) {
        String nodeId = node.getId();
        
        // Track connection attempts
        connectionAttempts.computeIfAbsent(nodeId, k -> new AtomicInteger(0))
            .incrementAndGet();
        
        try {
            if (node.isConnected()) {
                updateNodeStatus(node, true);
                resetConnectionAttempts(nodeId);
                recordConnectionTime(nodeId);
            } else {
                updateNodeStatus(node, false);
                incrementFailedConnection(nodeId);
            }
        } catch (Exception e) {
            updateNodeStatus(node, false, e.getMessage());
            incrementFailedConnection(nodeId);
        }
    }
    
    @Scheduled(fixedRate = 10000) // Check every 10 seconds
    public void checkNetworkHealth() {
        for (String nodeId : nodeStatuses.keySet()) {
            NetworkNodeStatus status = nodeStatuses.get(nodeId);
            if (status != null && !status.isConnected()) {
                // Check if node has been disconnected for too long
                if (Instant.now().isAfter(status.getLastDisconnected().plusSeconds(30))) {
                    triggerNetworkAlert(nodeId, "Node has been disconnected for more than 30 seconds");
                }
            }
        }
    }
    
    private void updateNodeStatus(Node node, boolean isConnected) {
        updateNodeStatus(node, isConnected, null);
    }
    
    private void updateNodeStatus(Node node, boolean isConnected, String error) {
        String nodeId = node.getId();
        NetworkNodeStatus status = nodeStatuses.computeIfAbsent(
            nodeId,
            k -> new NetworkNodeStatus(nodeId)
        );
        
        status.setConnected(isConnected);
        status.setLastChecked(Instant.now());
        
        if (!isConnected) {
            status.setLastDisconnected(Instant.now());
            status.setError(error);
        } else {
            status.setLastConnected(Instant.now());
            status.setError(null);
        }
    }
    
    private void incrementFailedConnection(String nodeId) {
        failedConnections.computeIfAbsent(nodeId, k -> new AtomicInteger(0))
            .incrementAndGet();
    }
    
    private void resetConnectionAttempts(String nodeId) {
        connectionAttempts.put(nodeId, new AtomicInteger(0));
    }
    
    private void recordConnectionTime(String nodeId) {
        lastConnectionTimes.put(nodeId, Instant.now().toEpochMilli());
    }
    
    public NetworkHealthReport getNetworkHealthReport() {
        List<NodeHealthStatus> nodeStatuses = new ArrayList<>();
        int totalNodes = this.nodeStatuses.size();
        int connectedNodes = 0;
        int totalFailedConnections = 0;
        
        for (NetworkNodeStatus status : this.nodeStatuses.values()) {
            nodeStatuses.add(new NodeHealthStatus(
                status.getNodeId(),
                status.isConnected(),
                status.getLastConnected(),
                status.getLastDisconnected(),
                status.getError()
            ));
            
            if (status.isConnected()) {
                connectedNodes++;
            }
            totalFailedConnections += failedConnections.getOrDefault(
                status.getNodeId(),
                new AtomicInteger(0)
            ).get();
        }
        
        return new NetworkHealthReport(
            totalNodes,
            connectedNodes,
            totalFailedConnections,
            nodeStatuses
        );
    }
    
    private void triggerNetworkAlert(String nodeId, String message) {
        // TODO: Implement alert triggering mechanism
        System.out.println("Network Alert: Node " + nodeId + " - " + message);
    }
    
    @Data
    public static class NetworkNodeStatus {
        private final String nodeId;
        private boolean connected;
        private Instant lastChecked;
        private Instant lastConnected;
        private Instant lastDisconnected;
        private String error;
        
        public NetworkNodeStatus(String nodeId) {
            this.nodeId = nodeId;
            this.connected = false;
            this.lastChecked = Instant.now();
            this.lastConnected = null;
            this.lastDisconnected = null;
            this.error = null;
        }
    }
    
    @Data
    public static class NodeHealthStatus {
        private final String nodeId;
        private final boolean connected;
        private final Instant lastConnected;
        private final Instant lastDisconnected;
        private final String error;
    }
    
    @Data
    public static class NetworkHealthReport {
        private final int totalNodes;
        private final int connectedNodes;
        private final int totalFailedConnections;
        private final List<NodeHealthStatus> nodeStatuses;
    }
}
