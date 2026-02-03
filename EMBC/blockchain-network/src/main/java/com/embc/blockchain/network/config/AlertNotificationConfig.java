package com.embc.blockchain.network.config;

import com.embc.blockchain.network.service.AlertNotificationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

@Configuration
public class AlertNotificationConfig {
    
    @Value("${alert.notification.email.host:smtp.gmail.com}")
    private String emailHost;
    
    @Value("${alert.notification.email.port:587}")
    private int emailPort;
    
    @Value("${alert.notification.email.username:}")
    private String emailUsername;
    
    @Value("${alert.notification.email.password:}")
    private String emailPassword;
    
    @Bean
    public JavaMailSender javaMailSender() {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(emailHost);
        mailSender.setPort(emailPort);
        mailSender.setUsername(emailUsername);
        mailSender.setPassword(emailPassword);
        
        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.debug", "true");
        
        return mailSender;
    }
    
    @Bean
    public AlertNotificationProperties alertNotificationProperties() {
        return new AlertNotificationProperties();
    }
    
    @ConfigurationProperties(prefix = "alert.notification")
    public static class AlertNotificationProperties {
        private String emailFrom;
        private String emailTo;
        private boolean emailEnabled = true;
        private boolean slackEnabled = false;
        private String slackWebhookUrl;
        private boolean webhookEnabled = false;
        private String webhookUrl;
        private int notificationInterval = 300; // 5 minutes
        private int maxRetries = 3;
        private int retryDelay = 60; // 1 minute
        private int maxConcurrentNotifications = 10;
        
        // Getters and setters
        public String getEmailFrom() { return emailFrom; }
        public void setEmailFrom(String emailFrom) { this.emailFrom = emailFrom; }
        
        public String getEmailTo() { return emailTo; }
        public void setEmailTo(String emailTo) { this.emailTo = emailTo; }
        
        public boolean isEmailEnabled() { return emailEnabled; }
        public void setEmailEnabled(boolean emailEnabled) { this.emailEnabled = emailEnabled; }
        
        public boolean isSlackEnabled() { return slackEnabled; }
        public void setSlackEnabled(boolean slackEnabled) { this.slackEnabled = slackEnabled; }
        
        public String getSlackWebhookUrl() { return slackWebhookUrl; }
        public void setSlackWebhookUrl(String slackWebhookUrl) { this.slackWebhookUrl = slackWebhookUrl; }
        
        public boolean isWebhookEnabled() { return webhookEnabled; }
        public void setWebhookEnabled(boolean webhookEnabled) { this.webhookEnabled = webhookEnabled; }
        
        public String getWebhookUrl() { return webhookUrl; }
        public void setWebhookUrl(String webhookUrl) { this.webhookUrl = webhookUrl; }
        
        public int getNotificationInterval() { return notificationInterval; }
        public void setNotificationInterval(int notificationInterval) { this.notificationInterval = notificationInterval; }
        
        public int getMaxRetries() { return maxRetries; }
        public void setMaxRetries(int maxRetries) { this.maxRetries = maxRetries; }
        
        public int getRetryDelay() { return retryDelay; }
        public void setRetryDelay(int retryDelay) { this.retryDelay = retryDelay; }
        
        public int getMaxConcurrentNotifications() { return maxConcurrentNotifications; }
        public void setMaxConcurrentNotifications(int maxConcurrentNotifications) {
            this.maxConcurrentNotifications = maxConcurrentNotifications;
        }
    }
}
