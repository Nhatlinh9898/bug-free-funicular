package com.embc.blockchain.network.controller;

import com.embc.blockchain.network.service.SessionAlertService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/session/alerts")
public class SessionAlertController {
    
    private final SessionAlertService alertService;
    
    public SessionAlertController(SessionAlertService alertService) {
        this.alertService = alertService;
    }
    
    @GetMapping("/")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getActiveAlerts() {
        List<SessionAlertService.SessionAlert> alerts = alertService.getActiveAlerts();
        
        return ResponseEntity.ok(
            alerts.stream()
                .map(alert -> Map.of(
                    "id", alert.getId(),
                    "timestamp", alert.getTimestamp(),
                    "type", alert.getType(),
                    "description", alert.getDescription(),
                    "ipAddress", alert.getIpAddress(),
                    "username", alert.getUsername(),
                    "role", alert.getRole(),
                    "status", alert.getStatus()
                ))
                .collect(Collectors.toList())
        );
    }
    
    @GetMapping("/resolved")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getResolvedAlerts() {
        List<SessionAlertService.SessionAlert> alerts = alertService.getResolvedAlerts();
        
        return ResponseEntity.ok(
            alerts.stream()
                .map(alert -> Map.of(
                    "id", alert.getId(),
                    "timestamp", alert.getTimestamp(),
                    "type", alert.getType(),
                    "description", alert.getDescription(),
                    "ipAddress", alert.getIpAddress(),
                    "username", alert.getUsername(),
                    "role", alert.getRole(),
                    "status", alert.getStatus(),
                    "resolution", alert.getResolution(),
                    "resolutionTime", alert.getResolutionTime()
                ))
                .collect(Collectors.toList())
        );
    }
    
    @GetMapping("/{alertId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAlert(@PathVariable String alertId) {
        SessionAlertService.SessionAlert alert = alertService.getAlert(alertId);
        if (alert == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(Map.of(
            "id", alert.getId(),
            "timestamp", alert.getTimestamp(),
            "type", alert.getType(),
            "description", alert.getDescription(),
            "ipAddress", alert.getIpAddress(),
            "username", alert.getUsername(),
            "role", alert.getRole(),
            "status", alert.getStatus(),
            "resolution", alert.getResolution(),
            "resolutionTime", alert.getResolutionTime()
        ));
    }
    
    @PostMapping("/resolve/{alertId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> resolveAlert(
            @PathVariable String alertId,
            @RequestBody String resolution) {
        alertService.resolveAlert(alertId, resolution);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Integer>> getAlertStats() {
        return ResponseEntity.ok(alertService.getAlertStats());
    }
    
    @GetMapping("/types")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<String>> getAlertTypes() {
        return ResponseEntity.ok(
            Arrays.stream(SessionAlertService.AlertType.values())
                .map(Enum::toString)
                .collect(Collectors.toList())
        );
    }
    
    @GetMapping("/history")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getAlertHistory(
            @RequestParam(defaultValue = "24") int hours) {
        List<SessionAlertService.SessionAlert> alerts = alertService.getResolvedAlerts();
        
        return ResponseEntity.ok(
            alerts.stream()
                .filter(alert -> {
                    LocalDateTime resolutionTime = LocalDateTime.parse(
                        alert.getResolutionTime(),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                    );
                    return resolutionTime.isAfter(
                        LocalDateTime.now().minusHours(hours)
                    );
                })
                .map(alert -> Map.of(
                    "id", alert.getId(),
                    "timestamp", alert.getTimestamp(),
                    "type", alert.getType(),
                    "description", alert.getDescription(),
                    "ipAddress", alert.getIpAddress(),
                    "username", alert.getUsername(),
                    "role", alert.getRole(),
                    "status", alert.getStatus(),
                    "resolution", alert.getResolution(),
                    "resolutionTime", alert.getResolutionTime()
                ))
                .collect(Collectors.toList())
        );
    }
}
