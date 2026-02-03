package com.embc.blockchain.network.config;

import com.embc.blockchain.network.service.NotificationPreferenceService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.*;

@Configuration
public class NotificationPreferenceConfig {
    
    private final UserDetailsService userDetailsService;
    
    public NotificationPreferenceConfig(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }
    
    @Bean
    public NotificationPreferenceService notificationPreferenceService() {
        return new NotificationPreferenceService(userDetailsService);
    }
    
    @Bean
    public NotificationPreferenceProperties notificationPreferenceProperties() {
        return new NotificationPreferenceProperties();
    }
    
    @ConfigurationProperties(prefix = "notification.preferences")
    public static class NotificationPreferenceProperties {
        private Map<String, Boolean> defaultTypes = new HashMap<>();
        private Map<String, Boolean> defaultChannels = new HashMap<>();
        private Map<String, String> defaultTimes = new HashMap<>();
        private Map<String, Integer> defaultFrequencies = new HashMap<>();
        private Map<String, List<String>> defaultCategories = new HashMap<>();
        
        private int maxFrequency = 3600; // 1 hour
        private int minFrequency = 30; // 30 seconds
        private boolean allowCustomTimes = true;
        private boolean allowCustomCategories = true;
        private boolean allowFrequencyOverride = true;
        private int maxCategoriesPerType = 5;
        
        // Getters and setters
        public Map<String, Boolean> getDefaultTypes() { return defaultTypes; }
        public void setDefaultTypes(Map<String, Boolean> defaultTypes) {
            this.defaultTypes = defaultTypes;
        }
        
        public Map<String, Boolean> getDefaultChannels() { return defaultChannels; }
        public void setDefaultChannels(Map<String, Boolean> defaultChannels) {
            this.defaultChannels = defaultChannels;
        }
        
        public Map<String, String> getDefaultTimes() { return defaultTimes; }
        public void setDefaultTimes(Map<String, String> defaultTimes) {
            this.defaultTimes = defaultTimes;
        }
        
        public Map<String, Integer> getDefaultFrequencies() { return defaultFrequencies; }
        public void setDefaultFrequencies(Map<String, Integer> defaultFrequencies) {
            this.defaultFrequencies = defaultFrequencies;
        }
        
        public Map<String, List<String>> getDefaultCategories() { return defaultCategories; }
        public void setDefaultCategories(Map<String, List<String>> defaultCategories) {
            this.defaultCategories = defaultCategories;
        }
        
        public int getMaxFrequency() { return maxFrequency; }
        public void setMaxFrequency(int maxFrequency) { this.maxFrequency = maxFrequency; }
        
        public int getMinFrequency() { return minFrequency; }
        public void setMinFrequency(int minFrequency) { this.minFrequency = minFrequency; }
        
        public boolean isAllowCustomTimes() { return allowCustomTimes; }
        public void setAllowCustomTimes(boolean allowCustomTimes) {
            this.allowCustomTimes = allowCustomTimes;
        }
        
        public boolean isAllowCustomCategories() { return allowCustomCategories; }
        public void setAllowCustomCategories(boolean allowCustomCategories) {
            this.allowCustomCategories = allowCustomCategories;
        }
        
        public boolean isAllowFrequencyOverride() { return allowFrequencyOverride; }
        public void setAllowFrequencyOverride(boolean allowFrequencyOverride) {
            this.allowFrequencyOverride = allowFrequencyOverride;
        }
        
        public int getMaxCategoriesPerType() { return maxCategoriesPerType; }
        public void setMaxCategoriesPerType(int maxCategoriesPerType) {
            this.maxCategoriesPerType = maxCategoriesPerType;
        }
    }
    
    @Bean
    public NotificationPreferenceValidator notificationPreferenceValidator(
            NotificationPreferenceProperties properties) {
        return new NotificationPreferenceValidator(properties);
    }
    
    public static class NotificationPreferenceValidator {
        private final NotificationPreferenceProperties properties;
        
        public NotificationPreferenceValidator(NotificationPreferenceProperties properties) {
            this.properties = properties;
        }
        
        public boolean validateFrequency(int frequency) {
            return frequency >= properties.getMinFrequency() && 
                   frequency <= properties.getMaxFrequency();
        }
        
        public boolean validateTimeRange(String timeRange) {
            try {
                String[] times = timeRange.split("-");
                if (times.length != 2) {
                    return false;
                }
                LocalTime.parse(times[0]);
                LocalTime.parse(times[1]);
                return true;
            } catch (Exception e) {
                return false;
            }
        }
        
        public boolean validateCategories(List<String> categories) {
            return categories.size() <= properties.getMaxCategoriesPerType();
        }
        
        public boolean isCustomTimesAllowed() {
            return properties.isAllowCustomTimes();
        }
        
        public boolean isCustomCategoriesAllowed() {
            return properties.isAllowCustomCategories();
        }
        
        public boolean isFrequencyOverrideAllowed() {
            return properties.isAllowFrequencyOverride();
        }
    }
}
