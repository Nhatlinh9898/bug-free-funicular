package com.ecommerce.controller;

import com.ecommerce.dto.UserActivityRequest;
import com.ecommerce.dto.UserActivityResponse;
import com.ecommerce.service.UserActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/user-activities")
public class UserActivityController {
    
    @Autowired
    private UserActivityService userActivityService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<UserActivityResponse> logUserActivity(@RequestBody UserActivityRequest request) {
        UserActivityResponse response = userActivityService.logActivity(
            request.getUserId(),
            request.getUsername(),
            request.getAction(),
            request.getResourceType(),
            request.getResourceId(),
            request.getDetails(),
            request.getIpAddress(),
            request.getUserAgent(),
            request.getSessionId(),
            request.getStatus(),
            request.getSource(),
            request.getLocation(),
            request.getDeviceType(),
            request.getBrowser(),
            request.getOs(),
            request.getScreenResolution(),
            request.getLanguage(),
            request.getTimezone(),
            request.getNetwork(),
            request.getIsp(),
            request.getRole(),
            request.getDepartment(),
            request.getProject(),
            request.getEnvironment(),
            request.getApplication(),
            request.getVersion(),
            request.getBuild(),
            request.getDuration(),
            request.getFrequency(),
            request.getPattern(),
            request.getAnomalyScore(),
            request.getThreatLevel(),
            request.getComplianceStatus(),
            request.getAuditTrail(),
            request.getCorrelationId(),
            request.getTransactionId(),
            request.getRequestId(),
            request.getResponseTime(),
            request.getCpuUsage(),
            request.getMemoryUsage(),
            request.getDiskUsage(),
            request.getNetworkUsage(),
            request.getBatteryLevel(),
            request.getGpsStatus(),
            request.getGpsAccuracy(),
            request.getGpsSpeed(),
            request.getGpsHeading(),
            request.getGpsAltitude(),
            request.getGpsTimestamp(),
            request.getGpsProvider(),
            request.getGpsSatellites(),
            request.getGpsSignal(),
            request.getGpsError(),
            request.getGpsPermission()
        );
        
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<UserActivityResponse>> getUserActivitiesByUserId(@PathVariable String userId) {
        List<UserActivityResponse> activities = userActivityService.getUserActivitiesByUserId(userId);
        return new ResponseEntity<>(activities, HttpStatus.OK);
    }

    @GetMapping("/date-range")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<UserActivityResponse>> getUserActivitiesByDateRange(
            @RequestParam OffsetDateTime start,
            @RequestParam OffsetDateTime end) {
        List<UserActivityResponse> activities = userActivityService.getUserActivitiesByDateRange(start, end);
        return new ResponseEntity<>(activities, HttpStatus.OK);
    }

    @GetMapping("/role-action")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<UserActivityResponse>> getUserActivitiesByRoleAndAction(
            @RequestParam String role,
            @RequestParam String action) {
        List<UserActivityResponse> activities = userActivityService.getUserActivitiesByRoleAndAction(role, action);
        return new ResponseEntity<>(activities, HttpStatus.OK);
    }

    @GetMapping("/compliance-violations")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<UserActivityResponse>> getComplianceViolations() {
        List<UserActivityResponse> violations = userActivityService.getComplianceViolations();
        return new ResponseEntity<>(violations, HttpStatus.OK);
    }

    @GetMapping("/ip-addresses")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<UserActivityResponse>> getUserActivitiesByIpAddresses(
            @RequestParam List<String> ipAddresses) {
        List<UserActivityResponse> activities = userActivityService.getUserActivitiesByIpAddresses(ipAddresses);
        return new ResponseEntity<>(activities, HttpStatus.OK);
    }

    @GetMapping("/project-date-range")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<UserActivityResponse>> getUserActivitiesByProjectAndDateRange(
            @RequestParam String project,
            @RequestParam OffsetDateTime start,
            @RequestParam OffsetDateTime end) {
        List<UserActivityResponse> activities = userActivityService.getUserActivitiesByProjectAndDateRange(project, start, end);
        return new ResponseEntity<>(activities, HttpStatus.OK);
    }

    @GetMapping("/role-date-range")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<UserActivityResponse>> getUserActivitiesByRoleAndDateRange(
            @RequestParam String role,
            @RequestParam OffsetDateTime start,
            @RequestParam OffsetDateTime end) {
        List<UserActivityResponse> activities = userActivityService.getUserActivitiesByRoleAndDateRange(role, start, end);
        return new ResponseEntity<>(activities, HttpStatus.OK);
    }

    @GetMapping("/user-date-range")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<UserActivityResponse>> getUserActivitiesByUserIdAndDateRange(
            @RequestParam String userId,
            @RequestParam OffsetDateTime start,
            @RequestParam OffsetDateTime end) {
        List<UserActivityResponse> activities = userActivityService.getUserActivitiesByUserIdAndDateRange(userId, start, end);
        return new ResponseEntity<>(activities, HttpStatus.OK);
    }

    @GetMapping("/compliance-violations-date-range")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<UserActivityResponse>> getComplianceViolationsByDateRange(
            @RequestParam OffsetDateTime start,
            @RequestParam OffsetDateTime end) {
        List<UserActivityResponse> violations = userActivityService.getComplianceViolationsByDateRange(start, end);
        return new ResponseEntity<>(violations, HttpStatus.OK);
    }

    @GetMapping("/role-action-date-range")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<UserActivityResponse>> getActivitiesByRoleAndActionAndDateRange(
            @RequestParam String role,
            @RequestParam String action,
            @RequestParam OffsetDateTime start,
            @RequestParam OffsetDateTime end) {
        List<UserActivityResponse> activities = userActivityService.getActivitiesByRoleAndActionAndDateRange(role, action, start, end);
        return new ResponseEntity<>(activities, HttpStatus.OK);
    }

    @GetMapping("/ip-addresses-date-range")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<List<UserActivityResponse>> getActivitiesByIpAddressesAndDateRange(
            @RequestParam List<String> ipAddresses,
            @RequestParam OffsetDateTime start,
            @RequestParam OffsetDateTime end) {
        List<UserActivityResponse> activities = userActivityService.getActivitiesByIpAddressesAndDateRange(ipAddresses, start, end);
        return new ResponseEntity<>(activities, HttpStatus.OK);
    }
}
