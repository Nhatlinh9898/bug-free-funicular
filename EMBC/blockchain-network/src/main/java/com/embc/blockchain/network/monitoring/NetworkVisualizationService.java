package com.embc.blockchain.network.monitoring;

import com.embc.blockchain.network.Node;
import com.embc.blockchain.network.NodeConnection;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NetworkVisualizationService {
    
    private final NetworkHealthMonitor healthMonitor;
    
    public NetworkVisualization getNetworkVisualization() {
        NetworkHealthReport report = healthMonitor.getNetworkHealthReport();
        
        // Create network graph
        NetworkGraph graph = createNetworkGraph(report.getNodeStatuses());
        
        // Calculate network metrics
        NetworkMetrics metrics = calculateNetworkMetrics(graph);
        
        return new NetworkVisualization(graph, metrics);
    }
    
    private NetworkGraph createNetworkGraph(List<NodeHealthStatus> nodeStatuses) {
        Map<String, NetworkNode> nodes = new HashMap<>();
        Map<String, NetworkConnection> connections = new HashMap<>();
        
        // Create nodes
        for (NodeHealthStatus status : nodeStatuses) {
            NetworkNode node = new NetworkNode(
                status.getNodeId(),
                status.isConnected(),
                status.getError()
            );
            nodes.put(status.getNodeId(), node);
        }
        
        // Create connections
        for (NodeHealthStatus status : nodeStatuses) {
            if (status.isConnected()) {
                for (NodeHealthStatus other : nodeStatuses) {
                    if (!other.getNodeId().equals(status.getNodeId()) && other.isConnected()) {
                        String connectionId = getConnectionId(status.getNodeId(), other.getNodeId());
                        NetworkConnection connection = new NetworkConnection(
                            connectionId,
                            status.getNodeId(),
                            other.getNodeId(),
                            true
                        );
                        connections.put(connectionId, connection);
                    }
                }
            }
        }
        
        return new NetworkGraph(nodes, connections);
    }
    
    private String getConnectionId(String node1, String node2) {
        return node1.compareTo(node2) < 0 ? node1 + "_" + node2 : node2 + "_" + node1;
    }
    
    private NetworkMetrics calculateNetworkMetrics(NetworkGraph graph) {
        int totalNodes = graph.getNodes().size();
        int connectedNodes = (int) graph.getNodes()
            .values()
            .stream()
            .filter(NetworkNode::isConnected)
            .count();
        
        int totalConnections = graph.getConnections().size();
        int activeConnections = (int) graph.getConnections()
            .values()
            .stream()
            .filter(NetworkConnection::isActive)
            .count();
        
        double connectivity = (double) activeConnections / (totalNodes * (totalNodes - 1) / 2);
        
        return new NetworkMetrics(
            totalNodes,
            connectedNodes,
            totalConnections,
            activeConnections,
            connectivity
        );
    }
    
    @Data
    public static class NetworkVisualization {
        private final NetworkGraph graph;
        private final NetworkMetrics metrics;
    }
    
    @Data
    public static class NetworkGraph {
        private final Map<String, NetworkNode> nodes;
        private final Map<String, NetworkConnection> connections;
    }
    
    @Data
    public static class NetworkNode {
        private final String id;
        private final boolean connected;
        private final String error;
        private final List<String> connections;
        
        public NetworkNode(String id, boolean connected, String error) {
            this.id = id;
            this.connected = connected;
            this.error = error;
            this.connections = new ArrayList<>();
        }
    }
    
    @Data
    public static class NetworkConnection {
        private final String id;
        private final String fromNode;
        private final String toNode;
        private final boolean active;
        private final long latency;
        
        public NetworkConnection(String id, String fromNode, String toNode, boolean active) {
            this.id = id;
            this.fromNode = fromNode;
            this.toNode = toNode;
            this.active = active;
            this.latency = 0; // TODO: Implement latency measurement
        }
    }
    
    @Data
    public static class NetworkMetrics {
        private final int totalNodes;
        private final int connectedNodes;
        private final int totalConnections;
        private final int activeConnections;
        private final double connectivity;
        private final double averageLatency;
        private final double networkHealth;
        
        public NetworkMetrics(int totalNodes, int connectedNodes, 
                           int totalConnections, int activeConnections, 
                           double connectivity) {
            this.totalNodes = totalNodes;
            this.connectedNodes = connectedNodes;
            this.totalConnections = totalConnections;
            this.activeConnections = activeConnections;
            this.connectivity = connectivity;
            this.averageLatency = 0.0; // TODO: Implement latency calculation
            this.networkHealth = calculateNetworkHealth();
        }
        
        private double calculateNetworkHealth() {
            double connectivityScore = connectivity * 0.4;
            double connectionScore = (double) activeConnections / totalConnections * 0.3;
            double nodeScore = (double) connectedNodes / totalNodes * 0.3;
            return connectivityScore + connectionScore + nodeScore;
        }
    }
}
