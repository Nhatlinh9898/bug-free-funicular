package com.embc.blockchain.network.service;

import com.embc.blockchain.network.security.SessionManager;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class SessionAlertService {
    
    private final SessionManager sessionManager;
    private final Map<String, SessionAlert> activeAlerts = new ConcurrentHashMap<>();
    private final Map<String, SessionAlert> resolvedAlerts = new ConcurrentHashMap<>();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public SessionAlertService(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }
    
    public static class SessionAlert {
        private final String id;
        private final String timestamp;
        private final String type;
        private final String description;
        private final String ipAddress;
        private final String username;
        private final String role;
        private final String status;
        private final String resolution;
        private final String resolutionTime;
        
        public SessionAlert(
            String id,
            String type,
            String description,
            String ipAddress,
            String username,
            String role) {
            this.id = id;
            this.timestamp = LocalDateTime.now().format(formatter);
            this.type = type;
            this.description = description;
            this.ipAddress = ipAddress;
            this.username = username;
            this.role = role;
            this.status = "NEW";
            this.resolution = null;
            this.resolutionTime = null;
        }
        
        public void resolve(String resolution) {
            this.status = "RESOLVED";
            this.resolution = resolution;
            this.resolutionTime = LocalDateTime.now().format(formatter);
        }
        
        // Getters
        public String getId() { return id; }
        public String getTimestamp() { return timestamp; }
        public String getType() { return type; }
        public String getDescription() { return description; }
        public String getIpAddress() { return ipAddress; }
        public String getUsername() { return username; }
        public String getRole() { return role; }
        public String getStatus() { return status; }
        public String getResolution() { return resolution; }
        public String getResolutionTime() { return resolutionTime; }
    }
    
    public enum AlertType {
        MULTIPLE_SESSIONS,
        LONG_RUNNING_SESSION,
        SUSPICIOUS_IP,
        ROLE_SWITCHING,
        INVALID_ACCESS_ATTEMPT
    }
    
    @Scheduled(fixedRate = 180000) // Every 3 minutes
    public void detectAlerts() {
        List<SessionManager.SessionInfo> activeSessions = sessionManager.getActiveSessions();
        
        // Multiple sessions from same IP
        Map<String, List<SessionManager.SessionInfo>> sessionsByIp = activeSessions.stream()
            .collect(Collectors.groupingBy(SessionManager.SessionInfo::getIpAddress));
        
        sessionsByIp.forEach((ip, sessions) -> {
            if (sessions.size() > 3) {
                createAlert(
                    AlertType.MULTIPLE_SESSIONS,
                    "Multiple sessions detected from IP: " + ip,
                    ip,
                    sessions.get(0).getUsername(),
                    sessions.get(0).getRole()
                );
            }
        });
        
        // Long-running sessions
        long currentTime = LocalDateTime.now().toEpochSecond();
        activeSessions.forEach(session -> {
            long duration = currentTime - session.getLastAccessTime().toInstant().getEpochSecond();
            if (duration > 3600) { // > 1 hour
                createAlert(
                    AlertType.LONG_RUNNING_SESSION,
                    "Session running for " + duration/60 + " minutes",
                    session.getIpAddress(),
                    session.getUsername(),
                    session.getRole()
                );
            }
        });
        
        // Role switching detection
        Map<String, Set<String>> ipRoles = new HashMap<>();
        activeSessions.forEach(session -> {
            ipRoles.computeIfAbsent(session.getIpAddress(), k -> new HashSet<>())
                  .add(session.getRole());
        });
        
        ipRoles.forEach((ip, roles) -> {
            if (roles.size() > 1) {
                createAlert(
                    AlertType.ROLE_SWITCHING,
                    "Multiple roles detected from IP: " + ip + " - Roles: " + String.join(", ", roles),
                    ip,
                    null,
                    null
                );
            }
        });
    }
    
    private void createAlert(
            AlertType type,
            String description,
            String ipAddress,
            String username,
            String role) {
        
        String alertId = UUID.randomUUID().toString();
        SessionAlert alert = new SessionAlert(
            alertId,
            type.toString(),
            description,
            ipAddress,
            username,
            role
        );
        
        activeAlerts.put(alertId, alert);
    }
    
    public void resolveAlert(String alertId, String resolution) {
        SessionAlert alert = activeAlerts.remove(alertId);
        if (alert != null) {
            alert.resolve(resolution);
            resolvedAlerts.put(alertId, alert);
        }
    }
    
    public List<SessionAlert> getActiveAlerts() {
        return new ArrayList<>(activeAlerts.values());
    }
    
    public List<SessionAlert> getResolvedAlerts() {
        return new ArrayList<>(resolvedAlerts.values());
    }
    
    public SessionAlert getAlert(String alertId) {
        SessionAlert alert = activeAlerts.get(alertId);
        if (alert == null) {
            alert = resolvedAlerts.get(alertId);
        }
        return alert;
    }
    
    @Scheduled(fixedRate = 3600000) // Every hour
    public void cleanupOldAlerts() {
        LocalDateTime now = LocalDateTime.now();
        resolvedAlerts.values().removeIf(alert -> {
            LocalDateTime resolutionTime = LocalDateTime.parse(alert.getResolutionTime(), formatter);
            return now.minusDays(1).isAfter(resolutionTime); // Keep last 24 hours
        });
    }
    
    public Map<String, Integer> getAlertStats() {
        return activeAlerts.values().stream()
            .collect(Collectors.groupingBy(
                SessionAlert::getType,
                Collectors.summingInt(a -> 1)
            ));
    }
}
