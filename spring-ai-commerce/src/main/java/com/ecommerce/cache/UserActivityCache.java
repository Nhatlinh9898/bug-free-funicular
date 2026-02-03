package com.ecommerce.cache;

import com.ecommerce.model.UserActivity;
import com.ecommerce.repository.UserActivityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import java.time.OffsetDateTime;
import java.util.List;

@Component
public class UserActivityCache {
    
    @Autowired
    private UserActivityRepository userActivityRepository;
    
    @Cacheable(value = "userActivities", key = "#userId")
    public List<UserActivity> getCachedUserActivities(String userId) {
        return userActivityRepository.findByUserId(userId);
    }
    
    @Cacheable(value = "userActivitiesByDate", key = "#start + #end")
    public List<UserActivity> getCachedUserActivitiesByDateRange(OffsetDateTime start, OffsetDateTime end) {
        return userActivityRepository.findByTimestampBetween(start, end);
    }
    
    @Cacheable(value = "userActivitiesByRole", key = "#role")
    public List<UserActivity> getCachedUserActivitiesByRole(String role) {
        return userActivityRepository.findByRole(role);
    }
    
    @Cacheable(value = "userActivitiesByDepartment", key = "#department")
    public List<UserActivity> getCachedUserActivitiesByDepartment(String department) {
        return userActivityRepository.findByDepartment(department);
    }
    
    @Cacheable(value = "userActivitiesByProject", key = "#project")
    public List<UserActivity> getCachedUserActivitiesByProject(String project) {
        return userActivityRepository.findByProject(project);
    }
    
    @Cacheable(value = "userActivitiesByCompliance", key = "#complianceStatus")
    public List<UserActivity> getCachedUserActivitiesByComplianceStatus(String complianceStatus) {
        return userActivityRepository.findByComplianceStatus(complianceStatus);
    }
}
