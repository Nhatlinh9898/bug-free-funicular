package com.embc.blockchain.network.config;

import com.embc.blockchain.network.security.SessionManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;

import java.util.concurrent.TimeUnit;

@Configuration
@EnableScheduling
@EnableWebSecurity
public class SessionMonitoringConfig extends WebSecurityConfigurerAdapter {
    
    private final SessionManager sessionManager;
    
    public SessionMonitoringConfig(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }
    
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .authorizeRequests()
                .antMatchers("/api/v1/session/**").hasRole("ADMIN")
                .antMatchers("/session-monitor/**").hasRole("ADMIN")
                .and()
            .sessionManagement()
                .maximumSessions(100)
                .maxSessionsPreventsLogin(true)
                .and()
            .sessionFixation()
                .migrateSession()
                .and()
            .sessionCreationPolicy()
                .ifRequired()
                .and()
            .logout()
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID");
    }
    
    @Scheduled(fixedRate = 60000) // Every minute
    public void cleanupExpiredSessions() {
        sessionManager.cleanupExpiredSessions();
    }
    
    @Scheduled(fixedRate = 300000) // Every 5 minutes
    public void validateActiveSessions() {
        sessionManager.getActiveSessions().forEach(session -> {
            if (session.isExpired(sessionManager.getSessionTimeout())) {
                sessionManager.invalidateSession(session.getSessionId());
            }
        });
    }
    
    @Scheduled(fixedRate = 3600000) // Every hour
    public void generateSessionReport() {
        // TODO: Implement session report generation
        // This could include:
        // - Active session count
        // - Session distribution by role
        // - Session duration statistics
        // - Suspicious session patterns
    }
    
    @Bean
    public SessionManager sessionManager() {
        return new SessionManager();
    }
    
    @Bean
    public SessionManagerConfigProperties sessionManagerConfigProperties() {
        return new SessionManagerConfigProperties();
    }
}

@ConfigurationProperties(prefix = "session.manager")
public class SessionManagerConfigProperties {
    private long sessionTimeout = TimeUnit.HOURS.toMillis(1); // 1 hour
    private long cleanupInterval = TimeUnit.MINUTES.toMillis(1); // 1 minute
    private long validationInterval = TimeUnit.MINUTES.toMillis(5); // 5 minutes
    private long reportInterval = TimeUnit.HOURS.toMillis(1); // 1 hour
    private int maxSessions = 100;
    private boolean preventConcurrentLogins = true;
    private boolean enableSessionFixationProtection = true;
    private boolean enableSessionValidation = true;
    
    // Getters and setters
    public long getSessionTimeout() { return sessionTimeout; }
    public void setSessionTimeout(long sessionTimeout) { this.sessionTimeout = sessionTimeout; }
    
    public long getCleanupInterval() { return cleanupInterval; }
    public void setCleanupInterval(long cleanupInterval) { this.cleanupInterval = cleanupInterval; }
    
    public long getValidationInterval() { return validationInterval; }
    public void setValidationInterval(long validationInterval) { this.validationInterval = validationInterval; }
    
    public long getReportInterval() { return reportInterval; }
    public void setReportInterval(long reportInterval) { this.reportInterval = reportInterval; }
    
    public int getMaxSessions() { return maxSessions; }
    public void setMaxSessions(int maxSessions) { this.maxSessions = maxSessions; }
    
    public boolean isPreventConcurrentLogins() { return preventConcurrentLogins; }
    public void setPreventConcurrentLogins(boolean preventConcurrentLogins) {
        this.preventConcurrentLogins = preventConcurrentLogins;
    }
    
    public boolean isEnableSessionFixationProtection() { return enableSessionFixationProtection; }
    public void setEnableSessionFixationProtection(boolean enableSessionFixationProtection) {
        this.enableSessionFixationProtection = enableSessionFixationProtection;
    }
    
    public boolean isEnableSessionValidation() { return enableSessionValidation; }
    public void setEnableSessionValidation(boolean enableSessionValidation) {
        this.enableSessionValidation = enableSessionValidation;
    }
}
