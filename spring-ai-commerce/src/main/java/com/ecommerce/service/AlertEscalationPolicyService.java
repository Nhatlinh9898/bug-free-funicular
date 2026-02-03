package com.ecommerce.service;

import com.ecommerce.model.AlertEscalationPolicy;
import com.ecommerce.model.AlertHistory;
import com.ecommerce.repository.AlertEscalationPolicyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AlertEscalationPolicyService {
    
    @Autowired
    private AlertEscalationPolicyRepository escalationPolicyRepository;
    
    @Autowired
    private AlertHistoryService alertHistoryService;
    
    @Autowired
    private AlertRuleService alertRuleService;
    
    @Autowired
    private AlertTemplateService alertTemplateService;
    
    @Scheduled(fixedRate = 60000) // Every minute
    public void checkEscalations() {
        List<AlertEscalationPolicy> policies = escalationPolicyRepository.findByEnabledTrue();
        List<AlertHistory> pendingAlerts = alertHistoryService.getPendingAlerts();
        
        for (AlertEscalationPolicy policy : policies) {
            for (AlertHistory alert : pendingAlerts) {
                if (shouldEscalate(policy, alert)) {
                    escalateAlert(policy, alert);
                }
            }
        }
    }
    
    private boolean shouldEscalate(AlertEscalationPolicy policy, AlertHistory alert) {
        // Check if alert matches policy criteria
        if (!policy.getSeverity().equals(alert.getSeverity())) {
            return false;
        }
        
        // Check department filter if specified
        if (policy.getDepartment() != null && !policy.getDepartment().equals(alert.getDetails().get("department"))) {
            return false;
        }
        
        // Check role filter if specified
        if (policy.getRole() != null && !policy.getRole().equals(alert.getDetails().get("role"))) {
            return false;
        }
        
        // Check action type filter if specified
        if (policy.getActionType() != null && !policy.getActionType().equals(alert.getDetails().get("action"))) {
            return false;
        }
        
        // Check escalation interval
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime initialDelayTime = alert.getTriggeredAt().plusMinutes(policy.getInitialDelayMinutes());
        
        if (now.isBefore(initialDelayTime)) {
            return false;
        }
        
        // Check if it's time for next escalation
        OffsetDateTime lastEscalationTime = alert.getSentAt() != null ? alert.getSentAt() : initialDelayTime;
        OffsetDateTime nextEscalationTime = lastEscalationTime.plusMinutes(policy.getEscalationIntervalMinutes());
        
        return now.isAfter(nextEscalationTime);
    }
    
    private void escalateAlert(AlertEscalationPolicy policy, AlertHistory alert) {
        try {
            // Get current escalation level
            int currentLevel = alert.getDetails().get("escalationLevel") != null ? 
                Integer.parseInt(alert.getDetails().get("escalationLevel")) : 0;
            
            // Get next escalation target
            List<String> escalationPath = policy.getEscalationPath();
            if (currentLevel >= escalationPath.size()) {
                // Already at max level
                return;
            }
            
            String nextTarget = escalationPath.get(currentLevel);
            
            // Update alert details with new escalation level
            Map<String, String> details = new HashMap<>();
            details.putAll(alert.getDetails());
            details.put("escalationLevel", String.valueOf(currentLevel + 1));
            details.put("escalationTarget", nextTarget);
            
            // Update alert history
            alert.setDetails(details);
            alertHistoryService.updateAlertHistory(alert);
            
            // Send notification to next target
            AlertRule rule = alertRuleService.getAlertRuleById(alert.getRuleId());
            AlertTemplate template = alertTemplateService.getTemplateByType(rule.getNotificationType());
            
            String message = generateEscalationMessage(alert, template, currentLevel + 1);
            
            // Send notification based on type
            switch (rule.getNotificationType()) {
                case "EMAIL":
                    sendEmailNotification(alert, message);
                    break;
                case "SMS":
                    sendSMSNotification(alert, message);
                    break;
                case "SLACK":
                    sendSlackNotification(alert, message);
                    break;
                case "WEBHOOK":
                    sendWebhookNotification(alert, template);
                    break;
            }
            
            // Update alert status
            alertHistoryService.updateAlertStatus(alert.getAlertId(), "SENT", null);
        } catch (Exception e) {
            alertHistoryService.updateAlertStatus(alert.getAlertId(), "FAILED", e.getMessage());
        }
    }
    
    private String generateEscalationMessage(AlertHistory alert, AlertTemplate template, int level) {
        // Implement template rendering with escalation level
        return "";
    }
    
    private void sendEmailNotification(AlertHistory alert, String message) {
        // Implement email sending with escalation level
    }
    
    private void sendSMSNotification(AlertHistory alert, String message) {
        // Implement SMS sending with escalation level
    }
    
    private void sendSlackNotification(AlertHistory alert, String message) {
        // Implement Slack sending with escalation level
    }
    
    private void sendWebhookNotification(AlertHistory alert, AlertTemplate template) {
        // Implement webhook sending with escalation level
    }
}
