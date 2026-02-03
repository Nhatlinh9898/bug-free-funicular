package com.embc.blockchain.network.controller;

import com.embc.blockchain.network.security.SessionManager;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/session")
public class SessionController {
    
    private final SessionManager sessionManager;
    
    public SessionController(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }
    
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getSessionStatus(
            @AuthenticationPrincipal UserDetails userDetails) {
        String username = userDetails.getUsername();
        String role = userDetails.getAuthorities().iterator().next().getAuthority();
        
        return ResponseEntity.ok(Map.of(
            "authenticated", true,
            "username", username,
            "role", role,
            "timestamp", System.currentTimeMillis()
        ));
    }
    
    @GetMapping("/current")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> getCurrentSession() {
        String sessionId = sessionManager.getCurrentSessionId();
        SessionManager.SessionInfo session = sessionManager.getSession(sessionId);
        
        if (session == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(Map.of(
            "sessionId", session.getSessionId(),
            "username", session.getUsername(),
            "role", session.getRole(),
            "loginTime", session.getLoginTime(),
            "lastAccessTime", session.getLastAccessTime(),
            "ipAddress", session.getIpAddress()
        ));
    }
    
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getAllSessions() {
        return ResponseEntity.ok(
            sessionManager.getActiveSessions().stream()
                .map(session -> Map.of(
                    "sessionId", session.getSessionId(),
                    "username", session.getUsername(),
                    "role", session.getRole(),
                    "loginTime", session.getLoginTime(),
                    "lastAccessTime", session.getLastAccessTime(),
                    "ipAddress", session.getIpAddress(),
                    "isValid", session.isValid()
                ))
                .collect(Collectors.toList())
        );
    }
    
    @GetMapping("/expired")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getExpiredSessions() {
        return ResponseEntity.ok(
            sessionManager.getExpiredSessions().stream()
                .map(session -> Map.of(
                    "sessionId", session.getSessionId(),
                    "username", session.getUsername(),
                    "role", session.getRole(),
                    "loginTime", session.getLoginTime(),
                    "lastAccessTime", session.getLastAccessTime(),
                    "ipAddress", session.getIpAddress()
                ))
                .collect(Collectors.toList())
        );
    }
    
    @PostMapping("/invalidate/{sessionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> invalidateSession(@PathVariable String sessionId) {
        sessionManager.invalidateSession(sessionId);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/cleanup")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> cleanupExpiredSessions() {
        sessionManager.cleanupExpiredSessions();
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/validate/{sessionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Boolean>> validateSession(@PathVariable String sessionId) {
        return ResponseEntity.ok(Map.of(
            "valid", sessionManager.validateSession(sessionId)
        ));
    }
    
    @GetMapping("/username")
    public ResponseEntity<String> getCurrentUsername() {
        String username = sessionManager.getCurrentUsername();
        return ResponseEntity.ok(username);
    }
    
    @GetMapping("/role")
    public ResponseEntity<String> getCurrentRole() {
        String role = sessionManager.getCurrentRole();
        return ResponseEntity.ok(role);
    }
}
