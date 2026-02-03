package com.ecommerce.audit;

import com.ecommerce.model.UserActivity;
import com.ecommerce.repository.UserActivityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class UserActivityAuditService {
    
    @Autowired
    private UserActivityRepository userActivityRepository;
    
    public void auditUserActivity(UserActivity activity) {
        // Add audit trail
        activity.setAuditTrail(generateAuditTrail(activity));
        // Set correlation ID
        activity.setCorrelationId(generateCorrelationId());
        // Set timestamp
        activity.setTimestamp(OffsetDateTime.now());
        
        userActivityRepository.save(activity);
    }
    
    private String generateAuditTrail(UserActivity activity) {
        StringBuilder auditTrail = new StringBuilder();
        auditTrail.append("User: ").append(activity.getUsername())
                .append(" performed action: ").append(activity.getAction())
                .append(" on resource: ").append(activity.getResourceType())
                .append(" at: ").append(OffsetDateTime.now())
                .append(" from IP: ").append(activity.getIpAddress())
                .append(" using device: ").append(activity.getDeviceType())
                .append(" browser: ").append(activity.getBrowser())
                .append(" OS: ").append(activity.getOs());
        
        return auditTrail.toString();
    }
    
    private String generateCorrelationId() {
        return java.util.UUID.randomUUID().toString();
    }
    
    public List<UserActivity> getAuditTrailForUser(String userId) {
        return userActivityRepository.findByUserId(userId);
    }
    
    public List<UserActivity> getAuditTrailForResource(String resourceId) {
        return userActivityRepository.findByResourceId(resourceId);
    }
    
    public List<UserActivity> getAuditTrailForTimeRange(OffsetDateTime start, OffsetDateTime end) {
        return userActivityRepository.findByTimestampBetween(start, end);
    }
    
    public List<UserActivity> getAuditTrailForComplianceViolations() {
        return userActivityRepository.findByComplianceStatus("VIOLATION");
    }
}
