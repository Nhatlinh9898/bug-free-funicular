package com.embc.blockchain.network.service;

import com.embc.blockchain.network.service.SessionAlertService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.annotation.Value;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AlertNotificationService {
    
    private final SessionAlertService alertService;
    private final JavaMailSender mailSender;
    private final Map<String, String> notificationTemplates;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    @Value("${alert.notification.email.from}")
    private String fromEmail;
    
    @Value("${alert.notification.email.to}")
    private String toEmail;
    
    public AlertNotificationService(
        SessionAlertService alertService,
        JavaMailSender mailSender) {
        this.alertService = alertService;
        this.mailSender = mailSender;
        this.notificationTemplates = new ConcurrentHashMap<>();
        
        // Initialize templates
        initializeTemplates();
    }
    
    private void initializeTemplates() {
        notificationTemplates.put(
            SessionAlertService.AlertType.MULTIPLE_SESSIONS.toString(),
            "Multiple sessions detected from IP: %s. Active sessions: %d"
        );
        
        notificationTemplates.put(
            SessionAlertService.AlertType.LONG_RUNNING_SESSION.toString(),
            "Session running for %d minutes from IP: %s. Username: %s"
        );
        
        notificationTemplates.put(
            SessionAlertService.AlertType.SUSPICIOUS_IP.toString(),
            "Suspicious activity detected from IP: %s. Pattern: %s"
        );
        
        notificationTemplates.put(
            SessionAlertService.AlertType.ROLE_SWITCHING.toString(),
            "Role switching detected from IP: %s. Roles: %s"
        );
        
        notificationTemplates.put(
            SessionAlertService.AlertType.INVALID_ACCESS_ATTEMPT.toString(),
            "Invalid access attempt from IP: %s. Username: %s"
        );
    }
    
    @Scheduled(fixedRate = 300000) // Every 5 minutes
    public void sendNotifications() {
        List<SessionAlertService.SessionAlert> alerts = alertService.getActiveAlerts();
        
        alerts.forEach(alert -> {
            if (isNotificationRequired(alert)) {
                sendEmailNotification(alert);
            }
        });
    }
    
    private boolean isNotificationRequired(SessionAlertService.SessionAlert alert) {
        // Check if alert has been notified before
        return !alert.getStatus().equals("NOTIFIED");
    }
    
    private void sendEmailNotification(SessionAlertService.SessionAlert alert) {
        String template = notificationTemplates.get(alert.getType());
        if (template == null) {
            template = "Alert: %s\nDescription: %s";
        }
        
        String message = String.format(
            template,
            alert.getIpAddress(),
            alert.getDescription()
        );
        
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setFrom(fromEmail);
        mailMessage.setTo(toEmail);
        mailMessage.setSubject("Blockchain Network Alert - " + alert.getType());
        mailMessage.setText(message);
        
        try {
            mailSender.send(mailMessage);
            markAsNotified(alert);
        } catch (Exception e) {
            // Log error
            System.err.println("Failed to send notification: " + e.getMessage());
        }
    }
    
    private void markAsNotified(SessionAlertService.SessionAlert alert) {
        alertService.resolveAlert(alert.getId(), "Notified via email");
    }
    
    public void sendCustomNotification(
            String type,
            String description,
            String ipAddress,
            String username,
            String role) {
        
        String message = String.format(
            "Custom Alert: %s\nDescription: %s\nIP: %s\nUser: %s\nRole: %s",
            type,
            description,
            ipAddress,
            username,
            role
        );
        
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setFrom(fromEmail);
        mailMessage.setTo(toEmail);
        mailMessage.setSubject("Blockchain Network Custom Alert - " + type);
        mailMessage.setText(message);
        
        try {
            mailSender.send(mailMessage);
        } catch (Exception e) {
            // Log error
            System.err.println("Failed to send custom notification: " + e.getMessage());
        }
    }
    
    public void sendSlackNotification(
            String webhookUrl,
            String type,
            String description,
            String ipAddress,
            String username,
            String role) {
        
        String message = String.format(
            "*Blockchain Network Alert - %s*\n" +
            "*Type:* %s\n" +
            "*Description:* %s\n" +
            "*IP:* %s\n" +
            "*User:* %s\n" +
            "*Role:* %s\n" +
            "*Timestamp:* %s",
            type,
            type,
            description,
            ipAddress,
            username,
            role,
            LocalDateTime.now().format(formatter)
        );
        
        // TODO: Implement Slack webhook integration
        // This would typically use a Slack API client
    }
    
    public void sendWebhookNotification(
            String webhookUrl,
            String type,
            String description,
            String ipAddress,
            String username,
            String role) {
        
        Map<String, Object> payload = Map.of(
            "type", type,
            "description", description,
            "ipAddress", ipAddress,
            "username", username,
            "role", role,
            "timestamp", LocalDateTime.now().format(formatter)
        );
        
        // TODO: Implement webhook integration
        // This would typically use an HTTP client
    }
}
