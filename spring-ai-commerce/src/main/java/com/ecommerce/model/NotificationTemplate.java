package com.ecommerce.model;

import javax.persistence.*;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonInclude;

@Data
@Entity
@Table(name = "notification_templates")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NotificationTemplate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String type; // EMAIL, SMS, SLACK, WEBHOOK, PUSH, IN_APP
    
    @Column(nullable = false)
    private String category; // SECURITY, COMPLIANCE, PERFORMANCE, etc.
    
    @Column(nullable = false)
    private String severity; // LOW, MEDIUM, HIGH, CRITICAL
    
    @Column(nullable = true)
    private String department; // Optional department filter
    
    @Column(nullable = true)
    private String role; // Optional role filter
    
    @Column(nullable = true)
    private String actionType; // Optional action type filter
    
    @Column(nullable = false)
    private String subject; // For email templates
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String body; // Template body with variables
    
    @Column(nullable = true)
    private String webhookUrl; // For webhook templates
    
    @Column(nullable = true)
    private String webhookMethod; // POST, GET, etc.
    
    @Column(nullable = true, columnDefinition = "TEXT")
    private String webhookPayload; // JSON template
    
    @Column(nullable = true, columnDefinition = "TEXT")
    private String webhookHeaders; // JSON of headers
    
    @Column(nullable = true, columnDefinition = "TEXT")
    private String slackChannel; // For Slack templates
    
    @Column(nullable = true, columnDefinition = "TEXT")
    private String slackAttachments; // JSON array of attachments
    
    @Column(nullable = true)
    private String pushTitle; // For push notifications
    
    @Column(nullable = true, columnDefinition = "TEXT")
    private String pushData; // JSON data payload
    
    @Column(nullable = true)
    private String inAppTitle; // For in-app notifications
    
    @Column(nullable = true, columnDefinition = "TEXT")
    private String inAppData; // JSON data payload
    
    @Column(nullable = false)
    private boolean enabled;
    
    @Column(nullable = false)
    private String variables; // JSON array of template variables
    
    @Column(nullable = false)
    private OffsetDateTime createdAt;
    
    @Column(nullable = false)
    private OffsetDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        enabled = true;
        createdAt = OffsetDateTime.now();
        updatedAt = OffsetDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
