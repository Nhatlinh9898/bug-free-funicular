package com.ecommerce.model;

import java.time.LocalDateTime;
import javax.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "alerts")
public class Alert {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String alertId;

    @Enumerated(EnumType.STRING)
    private AlertType type;

    @Enumerated(EnumType.STRING)
    private AlertSeverity severity;

    @Enumerated(EnumType.STRING)
    private AlertStatus status;

    private String title;
    private String description;
    private String details;
    private String affectedNode;
    private String affectedComponent;
    private LocalDateTime detectedAt;
    private LocalDateTime resolvedAt;
    private String resolutionDetails;
    private String assignedTo;
    private Integer responseTime;

    @Enumerated(EnumType.STRING)
    public enum AlertType {
        NETWORK,
        BLOCKCHAIN,
        SYSTEM,
        COMPLIANCE,
        SECURITY
    }

    @Enumerated(EnumType.STRING)
    public enum AlertSeverity {
        CRITICAL,
        HIGH,
        MEDIUM,
        LOW
    }

    @Enumerated(EnumType.STRING)
    public enum AlertStatus {
        ACTIVE,
        RESOLVED,
        IGNORED,
        PENDING
    }
}
