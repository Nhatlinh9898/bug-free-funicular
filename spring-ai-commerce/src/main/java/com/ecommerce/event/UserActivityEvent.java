package com.ecommerce.event;

import lombok.Data;
import java.time.OffsetDateTime;

@Data
public class UserActivityEvent {
    private String userId;
    private String username;
    private String action;
    private String resourceType;
    private String resourceId;
    private String details;
    private OffsetDateTime timestamp;
    private String ipAddress;
    private String userAgent;
    private String status;
    private String complianceStatus;
    private String threatLevel;
    private String anomalyScore;
}
