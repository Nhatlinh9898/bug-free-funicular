package com.ecommerce.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender emailSender;
    
    public void sendSimpleEmail(String toEmail, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("blockchain-monitor@system.com");
        message.setTo(toEmail);
        message.setSubject(subject);
        message.setText(body);
        
        emailSender.send(message);
    }
    
    public void sendAlertNotification(Alert alert, String toEmail) {
        String subject = "[BLOCKCHAIN MONITOR] New Alert: " + alert.getSeverity().name();
        String body = "Alert Type: " + alert.getType() + "\n"
                    + "Severity: " + alert.getSeverity() + "\n"
                    + "Status: " + alert.getStatus() + "\n"
                    + "Title: " + alert.getTitle() + "\n"
                    + "Description: " + alert.getDescription() + "\n"
                    + "Affected Node: " + alert.getAffectedNode() + "\n"
                    + "Timestamp: " + alert.getTimestamp();
        
        sendSimpleEmail(toEmail, subject, body);
    }
    
    public void sendRecommendationNotification(Recommendation recommendation, String toEmail) {
        String subject = "[BLOCKCHAIN MONITOR] New Recommendation: " + recommendation.getPriority().name();
        String body = "Recommendation Type: " + recommendation.getType() + "\n"
                    + "Priority: " + recommendation.getPriority() + "\n"
                    + "Status: " + recommendation.getStatus() + "\n"
                    + "Title: " + recommendation.getTitle() + "\n"
                    + "Description: " + recommendation.getDescription() + "\n"
                    + "Solution: " + recommendation.getSolution() + "\n"
                    + "Impact: " + recommendation.getImpact() + "\n"
                    + "Timestamp: " + recommendation.getTimestamp();
        
        sendSimpleEmail(toEmail, subject, body);
    }
    
    public void sendNodeStatusNotification(Node node, String toEmail) {
        String subject = "[BLOCKCHAIN MONITOR] Node Status Update: " + node.getStatus();
        String body = "Node ID: " + node.getNodeId() + "\n"
                    + "Status: " + node.getStatus() + "\n"
                    + "Region: " + node.getRegion() + "\n"
                    + "Network: " + node.getNetwork() + "\n"
                    + "IP Address: " + node.getIp() + "\n"
                    + "Last Seen: " + node.getLastSeen();
        
        sendSimpleEmail(toEmail, subject, body);
    }
    
    public void sendMetricAnomalyNotification(Metric metric, String toEmail) {
        String subject = "[BLOCKCHAIN MONITOR] Metric Anomaly Detected";
        String body = "Metric Name: " + metric.getMetricName() + "\n"
                    + "Type: " + metric.getType() + "\n"
                    + "Value: " + metric.getValue() + "\n"
                    + "Unit: " + metric.getUnit() + "\n"
                    + "Confidence: " + metric.getConfidence() + "\n"
                    + "Source: " + metric.getSource() + "\n"
                    + "Timestamp: " + metric.getTimestamp();
        
        sendSimpleEmail(toEmail, subject, body);
    }
    
    public void sendPasswordResetEmail(String toEmail, String resetToken) {
        String subject = "[BLOCKCHAIN MONITOR] Password Reset Request";
        String body = "You have requested to reset your password.\n"
                    + "Please click the following link to reset your password:\n"
                    + "http://your-domain.com/reset-password?token=" + resetToken;
        
        sendSimpleEmail(toEmail, subject, body);
    }
}
