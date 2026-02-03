package com.ecommerce.websocket;

import com.ecommerce.event.UserActivityEvent;
import com.ecommerce.service.AnomalyDetectionService;
import com.ecommerce.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class UserActivityEventHandler {
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    @Autowired
    private AnomalyDetectionService anomalyDetectionService;
    
    @Autowired
    private EmailService emailService;
    
    @Async
    @EventListener
    public void handleUserActivityEvent(UserActivityEvent event) {
        // Broadcast to all subscribers
        messagingTemplate.convertAndSend("/topic/user-activities/new", event);
        
        // Send to specific user if available
        if (event.getUserId() != null) {
            messagingTemplate.convertAndSendToUser(
                event.getUserId(),
                "/queue/user-activities/new",
                event
            );
        }
        
        // Detect anomalies
        anomalyDetectionService.detectAnomalies(event);
        
        // Handle compliance violations
        if ("VIOLATION".equals(event.getComplianceStatus())) {
            handleComplianceViolation(event);
        }
        
        // Handle high threat level anomalies
        if (event.getThreatLevel() != null && 
            (event.getThreatLevel().equals("CRITICAL") || event.getThreatLevel().equals("HIGH"))) {
            handleHighThreatAnomaly(event);
        }
    }
    
    private void handleComplianceViolation(UserActivityEvent event) {
        // Send violation notification
        messagingTemplate.convertAndSendToUser(
            event.getUserId(),
            "/queue/user-activities/violation",
            event
        );
        
        // Send email notification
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
    
    private void handleHighThreatAnomaly(UserActivityEvent event) {
        // Send anomaly notification
        messagingTemplate.convertAndSendToUser(
            event.getUserId(),
            "/queue/user-activities/anomaly",
            event
        );
        
        // Send email notification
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
