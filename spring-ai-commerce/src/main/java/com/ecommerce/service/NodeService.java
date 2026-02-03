package com.ecommerce.service;

import com.ecommerce.model.Node;
import com.ecommerce.repository.NodeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class NodeService {
    @Autowired
    private NodeRepository nodeRepository;

    public List<Node> getAllNodes() {
        return nodeRepository.findAll();
    }

    public Optional<Node> getNodeById(String nodeId) {
        return nodeRepository.findByNodeId(nodeId);
    }

    public List<Node> getNodesByStatus(Node.NodeStatus status) {
        return nodeRepository.findByStatus(status);
    }

    public List<Node> getNodesByType(Node.NodeType type) {
        return nodeRepository.findByType(type);
    }

    public List<Node> getNodesByRegion(String region) {
        return nodeRepository.findByRegion(region);
    }

    public List<Node> getActiveNodes() {
        return nodeRepository.findActiveNodes(LocalDateTime.now().minusMinutes(5));
    }

    public Long countNodesByStatus(Node.NodeStatus status) {
        return nodeRepository.countByStatus(status);
    }

    public Long countNodesByType(Node.NodeType type) {
        return nodeRepository.countByType(type);
    }

    public Node createNode(Node node) {
        return nodeRepository.save(node);
    }

    public Node updateNode(Node node) {
        return nodeRepository.save(node);
    }

    public void deleteNode(String nodeId) {
        Optional<Node> node = nodeRepository.findByNodeId(nodeId);
        node.ifPresent(nodeRepository::delete);
    }

    public List<Node> getLatestNodes() {
        return nodeRepository.findLatestNodes();
    }
}
