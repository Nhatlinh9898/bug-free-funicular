package com.embc.blockchain.network.controller;

import com.embc.blockchain.network.service.AlertNotificationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {
    
    private final AlertNotificationService notificationService;
    private final Map<String, Notification> notifications = new ConcurrentHashMap<>();
    
    public NotificationController(AlertNotificationService notificationService) {
        this.notificationService = notificationService;
    }
    
    public static class Notification {
        private final String id;
        private final LocalDateTime timestamp;
        private final String type;
        private final String status;
        private final String recipient;
        private final String message;
        private final String error;
        private final int retryCount;
        
        public Notification(
            String id,
            String type,
            String recipient,
            String message) {
            this.id = id;
            this.timestamp = LocalDateTime.now();
            this.type = type;
            this.status = "PENDING";
            this.recipient = recipient;
            this.message = message;
            this.error = null;
            this.retryCount = 0;
        }
        
        public void updateStatus(String status, String error) {
            this.status = status;
            this.error = error;
        }
        
        public void incrementRetryCount() {
            this.retryCount++;
        }
        
        // Getters
        public String getId() { return id; }
        public LocalDateTime getTimestamp() { return timestamp; }
        public String getType() { return type; }
        public String getStatus() { return status; }
        public String getRecipient() { return recipient; }
        public String getMessage() { return message; }
        public String getError() { return error; }
        public int getRetryCount() { return retryCount; }
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getNotifications(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "100") int limit) {
        
        List<Notification> filtered = notifications.values().stream()
            .filter(n -> {
                if (search != null && 
                    !n.getMessage().contains(search) &&
                    !n.getRecipient().contains(search) &&
                    !n.getType().contains(search)) {
                    return false;
                }
                if (type != null && !n.getType().equals(type)) {
                    return false;
                }
                if (status != null && !n.getStatus().equals(status)) {
                    return false;
                }
                return true;
            })
            .sorted(Comparator.comparing(Notification::getTimestamp).reversed())
            .limit(limit)
            .collect(Collectors.toList());
        
        Map<String, Integer> typeStats = filtered.stream()
            .collect(Collectors.groupingBy(
                Notification::getType,
                Collectors.summingInt(n -> 1)
            ));
        
        Map<String, Integer> statusStats = filtered.stream()
            .collect(Collectors.groupingBy(
                Notification::getStatus,
                Collectors.summingInt(n -> 1)
            ));
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", filtered.size());
        stats.put("pending", statusStats.getOrDefault("PENDING", 0));
        stats.put("failed", statusStats.getOrDefault("FAILED", 0));
        stats.put("successful", statusStats.getOrDefault("SUCCESS", 0));
        
        return ResponseEntity.ok(Map.of(
            "notifications", filtered,
            "stats", stats,
            "charts", Map.of(
                "typeStats", typeStats,
                "statusStats", statusStats
            )
        ));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Notification> getNotification(@PathVariable String id) {
        Notification notification = notifications.get(id);
        if (notification == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(notification);
    }
    
    @PostMapping("/retry/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> retryNotification(@PathVariable String id) {
        Notification notification = notifications.get(id);
        if (notification == null) {
            return ResponseEntity.notFound().build();
        }
        
        if (!notification.getStatus().equals("FAILED")) {
            return ResponseEntity.badRequest().build();
        }
        
        notification.updateStatus("PENDING", null);
        notification.incrementRetryCount();
        
        // Trigger notification retry
        notificationService.sendCustomNotification(
            notification.getType(),
            notification.getMessage(),
            notification.getRecipient(),
            null, // username
            null // role
        );
        
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Notification> createNotification(
            @RequestBody Map<String, String> notificationData) {
        
        String id = UUID.randomUUID().toString();
        String type = notificationData.get("type");
        String recipient = notificationData.get("recipient");
        String message = notificationData.get("message");
        
        if (type == null || recipient == null || message == null) {
            return ResponseEntity.badRequest().build();
        }
        
        Notification notification = new Notification(id, type, recipient, message);
        notifications.put(id, notification);
        
        // Trigger notification
        notificationService.sendCustomNotification(type, message, recipient, null, null);
        
        return ResponseEntity.ok(notification);
    }
    
    @GetMapping("/types")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<String>> getNotificationTypes() {
        return ResponseEntity.ok(Arrays.asList(
            "EMAIL",
            "SLACK",
            "WEBHOOK",
            "CUSTOM"
        ));
    }
    
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getNotificationStats() {
        List<Notification> allNotifications = new ArrayList<>(notifications.values());
        
        Map<String, Integer> typeStats = allNotifications.stream()
            .collect(Collectors.groupingBy(
                Notification::getType,
                Collectors.summingInt(n -> 1)
            ));
        
        Map<String, Integer> statusStats = allNotifications.stream()
            .collect(Collectors.groupingBy(
                Notification::getStatus,
                Collectors.summingInt(n -> 1)
            ));
        
        return ResponseEntity.ok(Map.of(
            "total", allNotifications.size(),
            "byType", typeStats,
            "byStatus", statusStats
        ));
    }
    
    @GetMapping("/history")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Notification>> getNotificationHistory(
            @RequestParam(defaultValue = "24") int hours) {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(hours);
        
        return ResponseEntity.ok(
            notifications.values().stream()
                .filter(n -> n.getTimestamp().isAfter(cutoff))
                .sorted(Comparator.comparing(Notification::getTimestamp).reversed())
                .collect(Collectors.toList())
        );
    }
}
