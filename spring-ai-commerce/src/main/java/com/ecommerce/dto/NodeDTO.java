package com.ecommerce.dto;

import com.ecommerce.model.Node;
import lombok.Data;

@Data
public class NodeDTO {
    private Long id;
    private String nodeId;
    private String type;
    private String status;
    private String version;
    private String region;
    private String network;
    private String ipAddress;
    private Integer port;
    private String lastSeen;
    private String createdAt;
    private String updatedAt;

    public static NodeDTO fromEntity(Node node) {
        NodeDTO dto = new NodeDTO();
        dto.setId(node.getId());
        dto.setNodeId(node.getNodeId());
        dto.setType(node.getType().name());
        dto.setStatus(node.getStatus().name());
        dto.setVersion(node.getVersion());
        dto.setRegion(node.getRegion());
        dto.setNetwork(node.getNetwork());
        dto.setIpAddress(node.getIpAddress());
        dto.setPort(node.getPort());
        dto.setLastSeen(node.getLastSeen().toString());
        dto.setCreatedAt(node.getCreatedAt().toString());
        dto.setUpdatedAt(node.getUpdatedAt().toString());
        return dto;
    }

    public Node toEntity() {
        Node node = new Node();
        node.setId(id);
        node.setNodeId(nodeId);
        node.setType(Node.NodeType.valueOf(type));
        node.setStatus(Node.NodeStatus.valueOf(status));
        node.setVersion(version);
        node.setRegion(region);
        node.setNetwork(network);
        node.setIpAddress(ipAddress);
        node.setPort(port);
        node.setLastSeen(LocalDateTime.parse(lastSeen));
        node.setCreatedAt(LocalDateTime.parse(createdAt));
        node.setUpdatedAt(LocalDateTime.parse(updatedAt));
        return node;
    }
}
