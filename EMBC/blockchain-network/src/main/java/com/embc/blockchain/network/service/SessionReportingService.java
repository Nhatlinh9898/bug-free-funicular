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
public class SessionReportingService {
    
    private final SessionManager sessionManager;
    private final Map<String, SessionReport> sessionReports = new ConcurrentHashMap<>();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public SessionReportingService(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }
    
    public static class SessionReport {
        private final String timestamp;
        private final int activeSessions;
        private final int expiredSessions;
        private final int totalSessions;
        private final Map<String, Integer> sessionsByRole;
        private final Map<String, Integer> sessionsByIp;
        private final Map<String, Integer> sessionsByDuration;
        private final List<String> suspiciousActivities;
        
        public SessionReport(
            String timestamp,
            int activeSessions,
            int expiredSessions,
            int totalSessions,
            Map<String, Integer> sessionsByRole,
            Map<String, Integer> sessionsByIp,
            Map<String, Integer> sessionsByDuration,
            List<String> suspiciousActivities) {
            this.timestamp = timestamp;
            this.activeSessions = activeSessions;
            this.expiredSessions = expiredSessions;
            this.totalSessions = totalSessions;
            this.sessionsByRole = sessionsByRole;
            this.sessionsByIp = sessionsByIp;
            this.sessionsByDuration = sessionsByDuration;
            this.suspiciousActivities = suspiciousActivities;
        }
        
        // Getters
        public String getTimestamp() { return timestamp; }
        public int getActiveSessions() { return activeSessions; }
        public int getExpiredSessions() { return expiredSessions; }
        public int getTotalSessions() { return totalSessions; }
        public Map<String, Integer> getSessionsByRole() { return sessionsByRole; }
        public Map<String, Integer> getSessionsByIp() { return sessionsByIp; }
        public Map<String, Integer> getSessionsByDuration() { return sessionsByDuration; }
        public List<String> getSuspiciousActivities() { return suspiciousActivities; }
    }
    
    @Scheduled(fixedRate = 300000) // Every 5 minutes
    public void generateSessionReport() {
        LocalDateTime now = LocalDateTime.now();
        String timestamp = now.format(formatter);
        
        List<SessionManager.SessionInfo> activeSessions = sessionManager.getActiveSessions();
        List<SessionManager.SessionInfo> expiredSessions = sessionManager.getExpiredSessions();
        
        // Calculate statistics
        int activeCount = activeSessions.size();
        int expiredCount = expiredSessions.size();
        int total = activeCount + expiredCount;
        
        // Group by role
        Map<String, Integer> sessionsByRole = activeSessions.stream()
            .collect(Collectors.groupingBy(
                SessionManager.SessionInfo::getRole,
                Collectors.summingInt(s -> 1)
            ));
        
        // Group by IP
        Map<String, Integer> sessionsByIp = activeSessions.stream()
            .collect(Collectors.groupingBy(
                SessionManager.SessionInfo::getIpAddress,
                Collectors.summingInt(s -> 1)
            ));
        
        // Group by duration
        Map<String, Integer> sessionsByDuration = activeSessions.stream()
            .collect(Collectors.groupingBy(
                s -> {
                    long duration = now.toEpochSecond() - s.getLastAccessTime().toInstant().getEpochSecond();
                    if (duration < 300) return "<5m";
                    if (duration < 1800) return "5-30m";
                    if (duration < 3600) return "30-60m";
                    return ">60m";
                },
                Collectors.summingInt(s -> 1)
            ));
        
        // Detect suspicious activities
        List<String> suspiciousActivities = detectSuspiciousActivities(activeSessions);
        
        // Create report
        SessionReport report = new SessionReport(
            timestamp,
            activeCount,
            expiredCount,
            total,
            sessionsByRole,
            sessionsByIp,
            sessionsByDuration,
            suspiciousActivities
        );
        
        // Store report
        sessionReports.put(timestamp, report);
        
        // Clean up old reports
        cleanupOldReports();
    }
    
    private List<String> detectSuspiciousActivities(List<SessionManager.SessionInfo> sessions) {
        List<String> activities = new ArrayList<>();
        
        // Multiple sessions from same IP
        sessionsByIp.forEach((ip, count) -> {
            if (count > 3) {
                activities.add("Multiple sessions (" + count + ") from IP: " + ip);
            }
        });
        
        // Sessions with unusual duration
        sessions.forEach(session -> {
            long duration = LocalDateTime.now().toEpochSecond() - session.getLastAccessTime().toInstant().getEpochSecond();
            if (duration > 3600) { // > 1 hour
                activities.add("Long-running session (" + duration/60 + "m) from: " + session.getIpAddress());
            }
        });
        
        // Multiple roles from same IP
        Map<String, Set<String>> ipRoles = new HashMap<>();
        sessions.forEach(session -> {
            ipRoles.computeIfAbsent(session.getIpAddress(), k -> new HashSet<>())
                  .add(session.getRole());
        });
        
        ipRoles.forEach((ip, roles) -> {
            if (roles.size() > 1) {
                activities.add("Multiple roles from IP: " + ip + " - Roles: " + String.join(", ", roles));
            }
        });
        
        return activities;
    }
    
    private void cleanupOldReports() {
        LocalDateTime now = LocalDateTime.now();
        sessionReports.keySet().removeIf(timestamp -> {
            LocalDateTime reportTime = LocalDateTime.parse(timestamp, formatter);
            return now.minusHours(24).isAfter(reportTime); // Keep last 24 hours
        });
    }
    
    public List<SessionReport> getRecentReports(int limit) {
        return sessionReports.values()
            .stream()
            .sorted(Comparator.comparing(SessionReport::getTimestamp).reversed())
            .limit(limit)
            .collect(Collectors.toList());
    }
    
    public SessionReport getLatestReport() {
        return getRecentReports(1).stream().findFirst().orElse(null);
    }
    
    public Map<String, Integer> getSessionCountsByRole() {
        List<SessionManager.SessionInfo> activeSessions = sessionManager.getActiveSessions();
        return activeSessions.stream()
            .collect(Collectors.groupingBy(
                SessionManager.SessionInfo::getRole,
                Collectors.summingInt(s -> 1)
            ));
    }
    
    public Map<String, Integer> getSessionCountsByIp() {
        List<SessionManager.SessionInfo> activeSessions = sessionManager.getActiveSessions();
        return activeSessions.stream()
            .collect(Collectors.groupingBy(
                SessionManager.SessionInfo::getIpAddress,
                Collectors.summingInt(s -> 1)
            ));
    }
    
    public Map<String, Integer> getSessionCountsByDuration() {
        List<SessionManager.SessionInfo> activeSessions = sessionManager.getActiveSessions();
        return activeSessions.stream()
            .collect(Collectors.groupingBy(
                s -> {
                    long duration = LocalDateTime.now().toEpochSecond() - s.getLastAccessTime().toInstant().getEpochSecond();
                    if (duration < 300) return "<5m";
                    if (duration < 1800) return "5-30m";
                    if (duration < 3600) return "30-60m";
                    return ">60m";
                },
                Collectors.summingInt(s -> 1)
            ));
    }
}
