package com.embc.blockchain.network.service;

import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class NotificationPreferenceService {
    
    private final Map<String, UserPreferences> preferences = new ConcurrentHashMap<>();
    private final UserDetailsService userDetailsService;
    
    public NotificationPreferenceService(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
        initializeDefaultPreferences();
    }
    
    public static class UserPreferences {
        private final Map<String, Boolean> notificationTypes = new ConcurrentHashMap<>();
        private final Map<String, String> notificationTimes = new ConcurrentHashMap<>();
        private final Map<String, Integer> notificationFrequencies = new ConcurrentHashMap<>();
        private final Map<String, Boolean> notificationChannels = new ConcurrentHashMap<>();
        private final Map<String, List<String>> notificationCategories = new ConcurrentHashMap<>();
        
        public void setNotificationType(String type, boolean enabled) {
            notificationTypes.put(type, enabled);
        }
        
        public boolean isNotificationTypeEnabled(String type) {
            return notificationTypes.getOrDefault(type, true);
        }
        
        public void setNotificationTime(String type, String time) {
            notificationTimes.put(type, time);
        }
        
        public String getNotificationTime(String type) {
            return notificationTimes.getOrDefault(type, "08:00-17:00");
        }
        
        public void setNotificationFrequency(String type, int frequency) {
            notificationFrequencies.put(type, frequency);
        }
        
        public int getNotificationFrequency(String type) {
            return notificationFrequencies.getOrDefault(type, 300); // Default 5 minutes
        }
        
        public void setNotificationChannel(String channel, boolean enabled) {
            notificationChannels.put(channel, enabled);
        }
        
        public boolean isNotificationChannelEnabled(String channel) {
            return notificationChannels.getOrDefault(channel, true);
        }
        
        public void setNotificationCategories(String type, List<String> categories) {
            notificationCategories.put(type, categories);
        }
        
        public List<String> getNotificationCategories(String type) {
            return notificationCategories.getOrDefault(type, Collections.emptyList());
        }
        
        public Map<String, Boolean> getNotificationTypes() {
            return new HashMap<>(notificationTypes);
        }
        
        public Map<String, String> getNotificationTimes() {
            return new HashMap<>(notificationTimes);
        }
        
        public Map<String, Integer> getNotificationFrequencies() {
            return new HashMap<>(notificationFrequencies);
        }
        
        public Map<String, Boolean> getNotificationChannels() {
            return new HashMap<>(notificationChannels);
        }
        
        public Map<String, List<String>> getNotificationCategories() {
            return new HashMap<>(notificationCategories);
        }
    }
    
    private void initializeDefaultPreferences() {
        // Default notification types
        String[] defaultTypes = {"EMAIL", "SLACK", "WEBHOOK", "CUSTOM"};
        for (String type : defaultTypes) {
            preferences.computeIfAbsent(type, k -> new UserPreferences())
                .setNotificationType(type, true);
        }
        
        // Default notification channels
        String[] defaultChannels = {"EMAIL", "SLACK", "WEBHOOK"};
        for (String channel : defaultChannels) {
            preferences.computeIfAbsent(channel, k -> new UserPreferences())
                .setNotificationChannel(channel, true);
        }
        
        // Default notification times
        String[] defaultTimes = {"08:00-17:00", "24/7", "18:00-06:00"};
        for (String time : defaultTimes) {
            preferences.computeIfAbsent(time, k -> new UserPreferences())
                .setNotificationTime("DEFAULT", time);
        }
    }
    
    public UserPreferences getUserPreferences(String username) {
        return preferences.getOrDefault(username, new UserPreferences());
    }
    
    public void updateUserPreferences(String username, UserPreferences preferences) {
        this.preferences.put(username, preferences);
    }
    
    public Map<String, UserPreferences> getAllPreferences() {
        return new HashMap<>(preferences);
    }
    
    public boolean isNotificationAllowed(
            String username,
            String type,
            String channel,
            String category) {
        
        UserPreferences userPrefs = getUserPreferences(username);
        
        // Check if type is enabled
        if (!userPrefs.isNotificationTypeEnabled(type)) {
            return false;
        }
        
        // Check if channel is enabled
        if (!userPrefs.isNotificationChannelEnabled(channel)) {
            return false;
        }
        
        // Check if category is allowed
        List<String> allowedCategories = userPrefs.getNotificationCategories(type);
        if (!allowedCategories.isEmpty() && !allowedCategories.contains(category)) {
            return false;
        }
        
        return true;
    }
    
    public boolean isNotificationTimeAllowed(
            String username,
            String type,
            LocalDateTime time) {
        
        UserPreferences userPrefs = getUserPreferences(username);
        String timeRange = userPrefs.getNotificationTime(type);
        
        if (timeRange.equals("24/7")) {
            return true;
        }
        
        String[] times = timeRange.split("-");
        if (times.length != 2) {
            return true;
        }
        
        LocalDateTime startTime = LocalDateTime.of(
            time.toLocalDate(),
            LocalTime.parse(times[0])
        );
        
        LocalDateTime endTime = LocalDateTime.of(
            time.toLocalDate(),
            LocalTime.parse(times[1])
        );
        
        return time.isAfter(startTime) && time.isBefore(endTime);
    }
    
    public List<String> getEnabledNotificationTypes(String username) {
        UserPreferences prefs = getUserPreferences(username);
        return prefs.getNotificationTypes().entrySet().stream()
            .filter(Map.Entry::getValue)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }
    
    public List<String> getEnabledNotificationChannels(String username) {
        UserPreferences prefs = getUserPreferences(username);
        return prefs.getNotificationChannels().entrySet().stream()
            .filter(Map.Entry::getValue)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }
    
    public List<String> getNotificationCategories(String username, String type) {
        UserPreferences prefs = getUserPreferences(username);
        return prefs.getNotificationCategories(type);
    }
    
    public int getNotificationFrequency(String username, String type) {
        UserPreferences prefs = getUserPreferences(username);
        return prefs.getNotificationFrequencies().getOrDefault(type, 300);
    }
    
    public void clearPreferences(String username) {
        preferences.remove(username);
    }
    
    public void resetToDefaults(String username) {
        clearPreferences(username);
        initializeDefaultPreferences();
    }
    
    public List<String> getAvailableNotificationTypes() {
        return Arrays.asList("EMAIL", "SLACK", "WEBHOOK", "CUSTOM");
    }
    
    public List<String> getAvailableNotificationChannels() {
        return Arrays.asList("EMAIL", "SLACK", "WEBHOOK");
    }
    
    public List<String> getAvailableNotificationTimes() {
        return Arrays.asList("08:00-17:00", "24/7", "18:00-06:00");
    }
    
    public List<String> getAvailableNotificationCategories() {
        return Arrays.asList(
            "SECURITY",
            "SYSTEM",
            "PERFORMANCE",
            "AUDIT",
            "COMPLIANCE"
        );
    }
}
