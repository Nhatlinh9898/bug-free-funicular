package com.embc.aiblockchain.model.education;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "notifications")
public class Notification extends BaseEntity {
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    @Enumerated(EnumType.STRING)
    private NotificationType type;
    
    @Enumerated(EnumType.STRING)
    private NotificationPriority priority = NotificationPriority.NORMAL;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id")
    private User sender;
    
    @ManyToMany
    @JoinTable(
        name = "notification_recipients",
        joinColumns = @JoinColumn(name = "notification_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> recipients = new HashSet<>();
    
    @ManyToMany
    @JoinTable(
        name = "notification_roles",
        joinColumns = @JoinColumn(name = "notification_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> targetRoles = new HashSet<>();
    
    private LocalDateTime sentAt = LocalDateTime.now();
    private LocalDateTime expiresAt;
    private String actionUrl;
    private boolean isRead = false;
    private boolean isImportant = false;
    
    @OneToMany(mappedBy = "notification", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<NotificationRead> readBy = new HashSet<>();
    
    public enum NotificationType {
        SYSTEM, ANNOUNCEMENT, ASSIGNMENT, EXAM, GRADE, PAYMENT, EVENT, WARNING
    }
    
    public enum NotificationPriority {
        LOW, NORMAL, HIGH, URGENT
    }
}
