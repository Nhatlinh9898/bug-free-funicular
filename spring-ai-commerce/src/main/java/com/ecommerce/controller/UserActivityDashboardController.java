package com.ecommerce.controller;

import com.ecommerce.dashboard.UserActivityDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.OffsetDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard/user-activities")
public class UserActivityDashboardController {
    
    @Autowired
    private UserActivityDashboardService dashboardService;
    
    @GetMapping("/overview")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<Map<String, Object>> getDashboardOverview() {
        return ResponseEntity.ok(dashboardService.getDashboardData());
    }
    
    @GetMapping("/trends/hourly")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<Map<String, Object>>> getHourlyActivityTrend() {
        return ResponseEntity.ok(dashboardService.getHourlyActivityTrend(OffsetDateTime.now()));
    }
    
    @GetMapping("/trends/daily")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<Map<String, Object>>> getDailyActivityTrend() {
        return ResponseEntity.ok(dashboardService.getDailyActivityTrend(OffsetDateTime.now()));
    }
    
    @GetMapping("/trends/weekly")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<Map<String, Object>>> getWeeklyActivityTrend() {
        return ResponseEntity.ok(dashboardService.getWeeklyActivityTrend(OffsetDateTime.now()));
    }
    
    @GetMapping("/users/top")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<Map<String, Object>>> getTopUsers() {
        return ResponseEntity.ok(dashboardService.getTopUsers(OffsetDateTime.now()));
    }
    
    @GetMapping("/users/distribution")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<Map<String, Long>> getUserActivityDistribution() {
        return ResponseEntity.ok(dashboardService.getUserActivityDistribution(OffsetDateTime.now()));
    }
    
    @GetMapping("/users/compliance")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<Map<String, Double>> getUserCompliance() {
        return ResponseEntity.ok(dashboardService.getUserCompliance(OffsetDateTime.now()));
    }
    
    @GetMapping("/devices")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<Map<String, Long>> getDeviceDistribution() {
        return ResponseEntity.ok(dashboardService.getDeviceDistribution(OffsetDateTime.now()));
    }
    
    @GetMapping("/browsers")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<Map<String, Long>> getBrowserDistribution() {
        return ResponseEntity.ok(dashboardService.getBrowserDistribution(OffsetDateTime.now()));
    }
    
    @GetMapping("/os")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<Map<String, Long>> getOSDistribution() {
        return ResponseEntity.ok(dashboardService.getOSDistribution(OffsetDateTime.now()));
    }
    
    @GetMapping("/compliance/departments")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<Map<String, Double>> getComplianceByDepartment() {
        return ResponseEntity.ok(dashboardService.getComplianceByDepartment(OffsetDateTime.now()));
    }
    
    @GetMapping("/compliance/roles")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<Map<String, Double>> getComplianceByRole() {
        return ResponseEntity.ok(dashboardService.getComplianceByRole(OffsetDateTime.now()));
    }
    
    @GetMapping("/violations/recent")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<Map<String, Object>>> getRecentViolations() {
        return ResponseEntity.ok(dashboardService.getRecentViolations(OffsetDateTime.now()));
    }
    
    @GetMapping("/anomalies/recent")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<Map<String, Object>>> getRecentAnomalies() {
        return ResponseEntity.ok(dashboardService.getRecentAnomalies(OffsetDateTime.now()));
    }
    
    @GetMapping("/anomalies/distribution")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<Map<String, Long>> getAnomalyDistribution() {
        return ResponseEntity.ok(dashboardService.getAnomalyDistribution(OffsetDateTime.now()));
    }
    
    @GetMapping("/threats/distribution")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<Map<String, Long>> getThreatLevelDistribution() {
        return ResponseEntity.ok(dashboardService.getThreatLevelDistribution(OffsetDateTime.now()));
    }
}
