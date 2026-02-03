package com.ecommerce.service;

import com.ecommerce.model.UserActivity;
import com.ecommerce.repository.UserActivityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class UserActivityCleaner {
    
    @Autowired
    private UserActivityRepository userActivityRepository;
    
    @Scheduled(cron = "0 0 0 * * ?") // Daily at midnight
    public void cleanupOldActivities() {
        OffsetDateTime cutoffDate = OffsetDateTime.now().minus(30, ChronoUnit.DAYS); // Keep last 30 days
        List<UserActivity> oldActivities = userActivityRepository.findByTimestampBefore(cutoffDate);
        
        if (!oldActivities.isEmpty()) {
            userActivityRepository.deleteAll(oldActivities);
        }
    }
}
