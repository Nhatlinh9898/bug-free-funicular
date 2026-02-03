package com.embc.blockchain.network;

import com.embc.blockchain.core.Block;
import com.embc.blockchain.core.Blockchain;
import com.embc.blockchain.consensus.ConsensusManager;
import lombok.Getter;
import lombok.Setter;
import java.net.InetSocketAddress;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Getter
@Setter
public class P2PNetwork {
    private final Map<String, Node> nodes;
    private final List<Block> pendingBlocks;
    private final Blockchain blockchain;
    private final ConsensusManager consensusManager;
    private final int maxConnections;
    private final int blockPropagationDelay;

    public P2PNetwork(Blockchain blockchain, ConsensusManager consensusManager) {
        this.nodes = new ConcurrentHashMap<>();
        this.pendingBlocks = new CopyOnWriteArrayList<>();
        this.blockchain = blockchain;
        this.consensusManager = consensusManager;
        this.maxConnections = 100;
        this.blockPropagationDelay = 1000; // 1 second
    }

    public void registerNode(String nodeId, InetSocketAddress address) {
        if (nodes.size() >= maxConnections) {
            throw new IllegalStateException("Maximum number of connections reached");
        }
        nodes.put(nodeId, new Node(nodeId, address));
    }

    public void unregisterNode(String nodeId) {
        nodes.remove(nodeId);
    }

    public void propagateBlock(Block block) {
        pendingBlocks.add(block);
        
        // Propagate to connected nodes
        nodes.values().forEach(node -> {
            if (node.isConnectedTo(block.getPreviousHash())) {
                try {
                    Thread.sleep(blockPropagationDelay);
                    sendBlockToNode(node, block);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
    }

    private void sendBlockToNode(Node node, Block block) {
        // Implementation of block sending logic
        // This would typically involve network communication
        // For now, we'll just validate and add the block
        try {
            consensusManager.validateBlock(block, blockchain);
            consensusManager.addBlock(block, blockchain);
        } catch (Exception e) {
            System.err.println("Failed to add block: " + e.getMessage());
        }
    }

    public void discoverNodes() {
        // Implementation of node discovery logic
        // This would typically involve network scanning
        // For now, we'll just simulate node discovery
        nodes.values().forEach(node -> {
            node.getConnectedNodes().forEach(address -> {
                if (!nodes.containsKey(address.toString())) {
                    registerNode(address.toString(), address);
                }
            });
        });
    }

    public void handleIncomingBlock(Block block) {
        try {
            consensusManager.validateBlock(block, blockchain);
            pendingBlocks.add(block);
            propagateBlock(block);
        } catch (Exception e) {
            System.err.println("Invalid block received: " + e.getMessage());
        }
    }

    public void syncBlockchain() {
        // Implementation of blockchain synchronization
        nodes.values().forEach(node -> {
            if (node.getBlockchainHeight() > blockchain.getSize()) {
                requestBlocksFromNode(node);
            }
        });
    }

    private void requestBlocksFromNode(Node node) {
        // Implementation of block request logic
        // This would typically involve network communication
        // For now, we'll just simulate block request
        int startHeight = blockchain.getSize();
        int endHeight = node.getBlockchainHeight();
        
        for (int i = startHeight; i < endHeight; i++) {
            Block block = node.getBlockAtHeight(i);
            handleIncomingBlock(block);
        }
    }
}
