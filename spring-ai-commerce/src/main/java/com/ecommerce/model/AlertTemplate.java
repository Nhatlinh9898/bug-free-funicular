package com.ecommerce.model;

import javax.persistence.*;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "alert_templates")
public class AlertTemplate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String type; // EMAIL, SMS, SLACK, WEBHOOK
    
    @Column(nullable = false)
    private String subject; // For email templates
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String body;
    
    @Column(nullable = true)
    private String webhookUrl; // For webhook templates
    
    @Column(nullable = true)
    private String webhookMethod; // POST, GET, etc.
    
    @Column(nullable = true)
    private String webhookPayload; // JSON template
    
    @Column(nullable = true)
    private String webhookHeaders; // JSON of headers
    
    @Column(nullable = false)
    private boolean enabled;
    
    @Column(nullable = false)
    private OffsetDateTime createdAt;
    
    @Column(nullable = false)
    private OffsetDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = OffsetDateTime.now();
        updatedAt = OffsetDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
