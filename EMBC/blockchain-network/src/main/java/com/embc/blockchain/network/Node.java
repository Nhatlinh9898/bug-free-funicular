package com.embc.blockchain.network;

import lombok.Data;
import java.net.InetSocketAddress;
import java.util.HashSet;
import java.util.Set;

@Data
public class Node {
    private String nodeId;
    private InetSocketAddress address;
    private Set<InetSocketAddress> connectedNodes;
    private boolean isMining;
    private long lastBlockTime;
    private int version;

    public Node(String nodeId, InetSocketAddress address) {
        this.nodeId = nodeId;
        this.address = address;
        this.connectedNodes = new HashSet<>();
        this.isMining = false;
        this.lastBlockTime = System.currentTimeMillis();
        this.version = 1;
    }

    public void connectToNode(InetSocketAddress nodeAddress) {
        connectedNodes.add(nodeAddress);
    }

    public void disconnectFromNode(InetSocketAddress nodeAddress) {
        connectedNodes.remove(nodeAddress);
    }

    public boolean isConnectedTo(InetSocketAddress nodeAddress) {
        return connectedNodes.contains(nodeAddress);
    }

    public void setMiningStatus(boolean isMining) {
        this.isMining = isMining;
        this.lastBlockTime = System.currentTimeMillis();
    }

    public boolean isStale() {
        long currentTime = System.currentTimeMillis();
        return (currentTime - lastBlockTime) > 300000; // 5 minutes
    }
}
