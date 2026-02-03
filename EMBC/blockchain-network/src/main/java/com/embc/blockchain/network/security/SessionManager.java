package com.embc.blockchain.network.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class SessionManager {
    private final Map<String, SessionInfo> activeSessions = new ConcurrentHashMap<>();
    private final Map<String, SessionInfo> expiredSessions = new ConcurrentHashMap<>();
    private final long sessionTimeout = TimeUnit.HOURS.toMillis(1); // 1 hour timeout
    
    public static class SessionInfo {
        private final String sessionId;
        private final String username;
        private final String role;
        private final Date loginTime;
        private final Date lastAccessTime;
        private final String ipAddress;
        private boolean isValid;
        
        public SessionInfo(String sessionId, String username, String role, String ipAddress) {
            this.sessionId = sessionId;
            this.username = username;
            this.role = role;
            this.loginTime = new Date();
            this.lastAccessTime = new Date();
            this.ipAddress = ipAddress;
            this.isValid = true;
        }
        
        // Getters
        public String getSessionId() { return sessionId; }
        public String getUsername() { return username; }
        public String getRole() { return role; }
        public Date getLoginTime() { return loginTime; }
        public Date getLastAccessTime() { return lastAccessTime; }
        public String getIpAddress() { return ipAddress; }
        public boolean isValid() { return isValid; }
        
        // Update last access time
        public void updateAccessTime() {
            this.lastAccessTime = new Date();
        }
        
        // Invalidate session
        public void invalidate() {
            this.isValid = false;
        }
        
        // Check if session is expired
        public boolean isExpired(long timeout) {
            return new Date().getTime() - lastAccessTime.getTime() > timeout;
        }
    }
    
    public SessionInfo createSession(String sessionId, String ipAddress) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new SecurityException("User not authenticated");
        }
        
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String username = userDetails.getUsername();
        String role = authentication.getAuthorities().iterator().next().getAuthority();
        
        SessionInfo session = new SessionInfo(sessionId, username, role, ipAddress);
        activeSessions.put(sessionId, session);
        return session;
    }
    
    public SessionInfo getSession(String sessionId) {
        return activeSessions.get(sessionId);
    }
    
    public void updateSession(String sessionId) {
        SessionInfo session = activeSessions.get(sessionId);
        if (session != null && session.isValid()) {
            session.updateAccessTime();
        }
    }
    
    public void invalidateSession(String sessionId) {
        SessionInfo session = activeSessions.remove(sessionId);
        if (session != null) {
            session.invalidate();
            expiredSessions.put(sessionId, session);
        }
    }
    
    public List<SessionInfo> getActiveSessions() {
        return new ArrayList<>(activeSessions.values());
    }
    
    public List<SessionInfo> getExpiredSessions() {
        return new ArrayList<>(expiredSessions.values());
    }
    
    public void cleanupExpiredSessions() {
        long currentTime = System.currentTimeMillis();
        activeSessions.values().removeIf(session -> {
            if (session.isExpired(sessionTimeout)) {
                session.invalidate();
                expiredSessions.put(session.getSessionId(), session);
                return true;
            }
            return false;
        });
    }
    
    public boolean validateSession(String sessionId) {
        SessionInfo session = activeSessions.get(sessionId);
        if (session == null || !session.isValid()) {
            return false;
        }
        if (session.isExpired(sessionTimeout)) {
            invalidateSession(sessionId);
            return false;
        }
        return true;
    }
    
    public String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return null;
    }
    
    public String getCurrentRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getAuthorities().iterator().next().getAuthority();
        }
        return null;
    }
}
