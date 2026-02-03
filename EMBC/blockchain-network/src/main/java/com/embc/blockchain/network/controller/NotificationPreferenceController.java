package com.embc.blockchain.network.controller;

import com.embc.blockchain.network.service.NotificationPreferenceService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.List;
import java.util.HashMap;

@RestController
@RequestMapping("/api/v1/notification/preferences")
public class NotificationPreferenceController {
    
    private final NotificationPreferenceService preferenceService;
    
    public NotificationPreferenceController(NotificationPreferenceService preferenceService) {
        this.preferenceService = preferenceService;
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAllPreferences() {
        Map<String, Object> response = new HashMap<>();
        response.put("types", preferenceService.getAvailableNotificationTypes());
        response.put("channels", preferenceService.getAvailableNotificationChannels());
        response.put("times", preferenceService.getAvailableNotificationTimes());
        response.put("categories", preferenceService.getAvailableNotificationCategories());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/user")
    public ResponseEntity<Map<String, Object>> getUserPreferences(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        String username = userDetails.getUsername();
        NotificationPreferenceService.UserPreferences prefs = 
            preferenceService.getUserPreferences(username);
        
        return ResponseEntity.ok(Map.of(
            "types", prefs.getNotificationTypes(),
            "channels", prefs.getNotificationChannels(),
            "times", prefs.getNotificationTimes(),
            "frequencies", prefs.getNotificationFrequencies(),
            "categories", prefs.getNotificationCategories()
        ));
    }
    
    @PostMapping("/user")
    public ResponseEntity<Void> updateUserPreferences(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, Object> preferences) {
        
        String username = userDetails.getUsername();
        NotificationPreferenceService.UserPreferences userPrefs = 
            preferenceService.getUserPreferences(username);
        
        // Update notification types
        if (preferences.containsKey("types")) {
            Map<String, Boolean> types = (Map<String, Boolean>) preferences.get("types");
            types.forEach(userPrefs::setNotificationType);
        }
        
        // Update notification channels
        if (preferences.containsKey("channels")) {
            Map<String, Boolean> channels = (Map<String, Boolean>) preferences.get("channels");
            channels.forEach(userPrefs::setNotificationChannel);
        }
        
        // Update notification times
        if (preferences.containsKey("times")) {
            Map<String, String> times = (Map<String, String>) preferences.get("times");
            times.forEach(userPrefs::setNotificationTime);
        }
        
        // Update notification frequencies
        if (preferences.containsKey("frequencies")) {
            Map<String, Integer> frequencies = (Map<String, Integer>) preferences.get("frequencies");
            frequencies.forEach(userPrefs::setNotificationFrequency);
        }
        
        // Update notification categories
        if (preferences.containsKey("categories")) {
            Map<String, List<String>> categories = (Map<String, List<String>>) preferences.get("categories");
            categories.forEach(userPrefs::setNotificationCategories);
        }
        
        preferenceService.updateUserPreferences(username, userPrefs);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/allowed")
    public ResponseEntity<Boolean> isNotificationAllowed(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String type,
            @RequestParam String channel,
            @RequestParam String category) {
        
        String username = userDetails.getUsername();
        return ResponseEntity.ok(
            preferenceService.isNotificationAllowed(username, type, channel, category)
        );
    }
    
    @GetMapping("/time/allowed")
    public ResponseEntity<Boolean> isNotificationTimeAllowed(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String type,
            @RequestParam String time) {
        
        String username = userDetails.getUsername();
        return ResponseEntity.ok(
            preferenceService.isNotificationTimeAllowed(username, type, LocalDateTime.parse(time))
        );
    }
    
    @GetMapping("/types")
    public ResponseEntity<List<String>> getAvailableTypes() {
        return ResponseEntity.ok(preferenceService.getAvailableNotificationTypes());
    }
    
    @GetMapping("/channels")
    public ResponseEntity<List<String>> getAvailableChannels() {
        return ResponseEntity.ok(preferenceService.getAvailableNotificationChannels());
    }
    
    @GetMapping("/times")
    public ResponseEntity<List<String>> getAvailableTimes() {
        return ResponseEntity.ok(preferenceService.getAvailableNotificationTimes());
    }
    
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAvailableCategories() {
        return ResponseEntity.ok(preferenceService.getAvailableNotificationCategories());
    }
    
    @PostMapping("/reset")
    public ResponseEntity<Void> resetPreferences(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        String username = userDetails.getUsername();
        preferenceService.resetToDefaults(username);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/clear")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> clearAllPreferences() {
        preferenceService.getAllPreferences().keySet().forEach(preferenceService::clearPreferences);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/export")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> exportPreferences() {
        return ResponseEntity.ok(preferenceService.getAllPreferences());
    }
    
    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> importPreferences(
            @RequestBody Map<String, Object> preferences) {
        
        preferences.forEach((username, prefData) -> {
            NotificationPreferenceService.UserPreferences prefs = 
                new NotificationPreferenceService.UserPreferences();
            
            if (prefData instanceof Map) {
                Map<String, Object> data = (Map<String, Object>) prefData;
                
                // Update types
                if (data.containsKey("types")) {
                    Map<String, Boolean> types = (Map<String, Boolean>) data.get("types");
                    types.forEach(prefs::setNotificationType);
                }
                
                // Update channels
                if (data.containsKey("channels")) {
                    Map<String, Boolean> channels = (Map<String, Boolean>) data.get("channels");
                    channels.forEach(prefs::setNotificationChannel);
                }
                
                // Update times
                if (data.containsKey("times")) {
                    Map<String, String> times = (Map<String, String>) data.get("times");
                    times.forEach(prefs::setNotificationTime);
                }
                
                // Update frequencies
                if (data.containsKey("frequencies")) {
                    Map<String, Integer> frequencies = (Map<String, Integer>) data.get("frequencies");
                    frequencies.forEach(prefs::setNotificationFrequency);
                }
                
                // Update categories
                if (data.containsKey("categories")) {
                    Map<String, List<String>> categories = (Map<String, List<String>>) data.get("categories");
                    categories.forEach(prefs::setNotificationCategories);
                }
                
                preferenceService.updateUserPreferences(username, prefs);
            }
        });
        
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/validate/time")
    public ResponseEntity<Boolean> validateNotificationTime(@RequestParam String timeRange) {
        try {
            String[] times = timeRange.split("-");
            if (times.length != 2) {
                return ResponseEntity.ok(false);
            }
            LocalTime.parse(times[0]);
            LocalTime.parse(times[1]);
            return ResponseEntity.ok(true);
        } catch (Exception e) {
            return ResponseEntity.ok(false);
        }
    }
    
    @GetMapping("/validate/frequency")
    public ResponseEntity<Boolean> validateNotificationFrequency(@RequestParam int frequency) {
        return ResponseEntity.ok(frequency > 0);
    }
    
    @GetMapping("/validate/category")
    public ResponseEntity<Boolean> validateNotificationCategory(@RequestParam String category) {
        return ResponseEntity.ok(
            preferenceService.getAvailableNotificationCategories().contains(category)
        );
    }
}
