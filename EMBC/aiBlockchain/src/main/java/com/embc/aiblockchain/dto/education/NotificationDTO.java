package com.embc.aiblockchain.dto.education;

import com.embc.aiblockchain.model.education.Notification;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NotificationDTO extends BaseDTO {
    private Long id;
    
    @NotBlank(message = "Title is required")
    private String title;
    
    private String content;
    private String excerpt;
    
    @NotNull(message = "Type is required")
    private Notification.NotificationType type;
    
    private Notification.NotificationPriority priority = Notification.NotificationPriority.NORMAL;
    
    private Long senderId;
    private String senderName;
    private String senderAvatar;
    
    private Set<Long> recipientIds;
    private Set<UserDTO> recipients;
    
    private Set<Long> roleIds;
    private Set<RoleDTO> targetRoles;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime sentAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expiresAt;
    
    private String actionUrl;
    private boolean isRead = false;
    private boolean isImportant = false;
    
    // For response only
    private Integer totalRecipients;
    private Integer readCount;
    private Integer unreadCount;
    
    // For filtering
    private LocalDateTime sentAtFrom;
    private LocalDateTime sentAtTo;
    private Boolean unreadOnly = false;
    private Boolean importantOnly = false;
    
    // For email notification
    private String subject;
    private String templateName;
    private boolean sendEmail = false;
    private boolean sendSms = false;
    private boolean sendInApp = true;
    
    // For batch operations
    private Set<Long> notificationIds;
}
