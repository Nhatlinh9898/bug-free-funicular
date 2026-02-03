package com.embc.blockchain.network.controller;

import com.embc.blockchain.network.service.SessionReportingService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/session/reporting")
public class SessionReportingController {
    
    private final SessionReportingService reportingService;
    
    public SessionReportingController(SessionReportingService reportingService) {
        this.reportingService = reportingService;
    }
    
    @GetMapping("/latest")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getLatestReport() {
        SessionReportingService.SessionReport report = reportingService.getLatestReport();
        if (report == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(Map.of(
            "timestamp", report.getTimestamp(),
            "activeSessions", report.getActiveSessions(),
            "expiredSessions", report.getExpiredSessions(),
            "totalSessions", report.getTotalSessions(),
            "sessionsByRole", report.getSessionsByRole(),
            "sessionsByIp", report.getSessionsByIp(),
            "sessionsByDuration", report.getSessionsByDuration(),
            "suspiciousActivities", report.getSuspiciousActivities()
        ));
    }
    
    @GetMapping("/history")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getReportHistory(
            @RequestParam(defaultValue = "10") int limit) {
        List<SessionReportingService.SessionReport> reports = reportingService.getRecentReports(limit);
        
        return ResponseEntity.ok(
            reports.stream()
                .map(report -> Map.of(
                    "timestamp", report.getTimestamp(),
                    "activeSessions", report.getActiveSessions(),
                    "expiredSessions", report.getExpiredSessions(),
                    "totalSessions", report.getTotalSessions(),
                    "sessionsByRole", report.getSessionsByRole(),
                    "sessionsByIp", report.getSessionsByIp(),
                    "sessionsByDuration", report.getSessionsByDuration(),
                    "suspiciousActivities", report.getSuspiciousActivities()
                ))
                .collect(Collectors.toList())
        );
    }
    
    @GetMapping("/stats/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Integer>> getSessionStatsByRole() {
        return ResponseEntity.ok(reportingService.getSessionCountsByRole());
    }
    
    @GetMapping("/stats/ip")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Integer>> getSessionStatsByIp() {
        return ResponseEntity.ok(reportingService.getSessionCountsByIp());
    }
    
    @GetMapping("/stats/duration")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Integer>> getSessionStatsByDuration() {
        return ResponseEntity.ok(reportingService.getSessionCountsByDuration());
    }
    
    @GetMapping("/alerts")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<String>> getCurrentAlerts() {
        SessionReportingService.SessionReport report = reportingService.getLatestReport();
        if (report == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(report.getSuspiciousActivities());
    }
    
    @GetMapping("/alerts/history")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getAlertHistory(
            @RequestParam(defaultValue = "24") int hours) {
        List<SessionReportingService.SessionReport> reports = reportingService.getRecentReports(24);
        
        return ResponseEntity.ok(
            reports.stream()
                .map(report -> Map.of(
                    "timestamp", report.getTimestamp(),
                    "alerts", report.getSuspiciousActivities()
                ))
                .collect(Collectors.toList())
        );
    }
    
    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getDashboardData() {
        SessionReportingService.SessionReport report = reportingService.getLatestReport();
        if (report == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(Map.of(
            "stats", Map.of(
                "activeSessions", report.getActiveSessions(),
                "expiredSessions", report.getExpiredSessions(),
                "totalSessions", report.getTotalSessions()
            ),
            "distributions", Map.of(
                "byRole", report.getSessionsByRole(),
                "byIp", report.getSessionsByIp(),
                "byDuration", report.getSessionsByDuration()
            ),
            "alerts", report.getSuspiciousActivities()
        ));
    }
}
