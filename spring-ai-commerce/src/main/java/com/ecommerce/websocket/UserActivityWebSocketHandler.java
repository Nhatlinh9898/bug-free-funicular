package com.ecommerce.websocket;

import com.ecommerce.event.UserActivityEvent;
import com.ecommerce.event.UserActivityEventPublisher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class UserActivityWebSocketHandler {
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    @Autowired
    private UserActivityEventPublisher eventPublisher;
    
    @EventListener
    public void handleUserActivityEvent(UserActivityEvent event) {
        // Send to all subscribers
        messagingTemplate.convertAndSend("/topic/user-activities/new", event);
        
        // Send to specific user if available
        if (event.getUserId() != null) {
            messagingTemplate.convertAndSendToUser(
                event.getUserId(),
                "/queue/user-activities/new",
                event
            );
        }
    }
    
    public void broadcastUserActivity(UserActivityEvent event) {
        eventPublisher.publishUserActivityEvent(event);
    }
    
    public void sendUserActivityToUser(String userId, UserActivityEvent event) {
        messagingTemplate.convertAndSendToUser(
            userId,
            "/queue/user-activities/new",
            event
        );
    }
    
    public void sendComplianceViolation(String userId, UserActivityEvent event) {
        messagingTemplate.convertAndSendToUser(
            userId,
            "/queue/user-activities/violation",
            event
        );
    }
    
    public void sendAnomalyDetection(String userId, UserActivityEvent event) {
        messagingTemplate.convertAndSendToUser(
            userId,
            "/queue/user-activities/anomaly",
            event
        );
    }
}
