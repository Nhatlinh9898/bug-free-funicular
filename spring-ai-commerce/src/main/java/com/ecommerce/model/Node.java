package com.ecommerce.model;

import java.time.LocalDateTime;
import javax.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "nodes")
public class Node {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String nodeId;

    @Enumerated(EnumType.STRING)
    private NodeType type;

    @Enumerated(EnumType.STRING)
    private NodeStatus status;

    private String version;
    private String region;
    private String network;
    private String ipAddress;
    private Integer port;
    private LocalDateTime lastSeen;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Enumerated(EnumType.STRING)
    public enum NodeType {
        VALIDATOR,
        FULL,
        LIGHT,
        ARCHIVE
    }

    @Enumerated(EnumType.STRING)
    public enum NodeStatus {
        ONLINE,
        OFFLINE,
        SYNCING,
        ERROR
    }
}
