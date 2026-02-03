package com.ecommerce.service.interface;

import com.ecommerce.dto.NodeDTO;
import com.ecommerce.model.Node;
import java.util.List;
import java.util.Optional;

public interface NodeServiceInterface {
    List<Node> getAllNodes();
    Optional<Node> getNodeById(String nodeId);
    List<Node> getNodesByStatus(Node.NodeStatus status);
    List<Node> getNodesByType(Node.NodeType type);
    List<Node> getNodesByRegion(String region);
    List<Node> getActiveNodes();
    Long countNodesByStatus(Node.NodeStatus status);
    Long countNodesByType(Node.NodeType type);
    Node createNode(Node node);
    Node updateNode(Node node);
    void deleteNode(String nodeId);
    List<Node> getLatestNodes();
    
    // DTO-specific methods
    List<NodeDTO> getAllNodesDTO();
    Optional<NodeDTO> getNodeDTOById(String nodeId);
    List<NodeDTO> getNodesDTOByStatus(String status);
    List<NodeDTO> getNodesDTOByType(String type);
    List<NodeDTO> getNodesDTOByRegion(String region);
    List<NodeDTO> getActiveNodesDTO();
    List<NodeDTO> getLatestNodesDTO();
    NodeDTO createNodeDTO(NodeDTO nodeDTO);
    NodeDTO updateNodeDTO(NodeDTO nodeDTO);
}
