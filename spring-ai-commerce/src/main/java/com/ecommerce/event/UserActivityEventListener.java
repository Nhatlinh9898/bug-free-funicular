package com.ecommerce.event;

import com.ecommerce.event.UserActivityEvent;
import com.ecommerce.service.EmailService;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class UserActivityEventListener {
    
    @Autowired
    private EmailService emailService;
    
    @Async
    @EventListener
    public void handleUserActivityEvent(UserActivityEvent event) {
        if ("VIOLATION".equals(event.getComplianceStatus())) {
            emailService.sendComplianceViolationNotification(
                event.getUserId(),
                event.getUsername(),
                event.getAction(),
                event.getResourceType(),
                event.getResourceId(),
                event.getDetails(),
                event.getIpAddress(),
                event.getTimestamp()
            );
        }
        
        if (Double.parseDouble(event.getAnomalyScore()) > 0.8) {
            emailService.sendAnomalyDetectionNotification(
                event.getUserId(),
                event.getUsername(),
                event.getAction(),
                event.getAnomalyScore(),
                event.getThreatLevel(),
                event.getTimestamp()
            );
        }
    }
}
