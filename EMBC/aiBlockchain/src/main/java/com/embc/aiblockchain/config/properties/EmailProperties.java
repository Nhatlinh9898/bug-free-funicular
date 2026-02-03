package com.embc.aiblockchain.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for email settings.
 */
@Configuration
@ConfigurationProperties(prefix = "app.email")
@Getter
@Setter
public class EmailProperties {
    
    /**
     * Base URL for links in emails
     */
    private String baseUrl;
    
    /**
     * Sender email address
     */
    private String from;
    
    /**
     * Sender name
     */
    private String senderName;
    
    /**
     * Settings for account activation emails
     */
    private final Activation activation = new Activation();
    
    /**
     * Settings for password reset emails
     */
    private final PasswordReset passwordReset = new PasswordReset();
    
    @Getter
    @Setter
    public static class Activation {
        /**
         * Expiration time in hours for activation links
         */
        private int expirationInHours = 24;
    }
    
    @Getter
    @Setter
    public static class PasswordReset {
        /**
         * Expiration time in minutes for password reset links
         */
        private int expirationInMinutes = 60;
    }
}
