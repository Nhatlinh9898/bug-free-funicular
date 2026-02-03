package com.ecommerce.service;

import com.ecommerce.model.AuditLog;
import com.ecommerce.repository.AuditLogRepository;
import com.ecommerce.security.JwtUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@Service
public class AuditLogService {
    
    @Autowired
    private AuditLogRepository auditLogRepository;
    
    @Value("${audit.log.retention.days:30}")
    private int retentionDays;
    
    @Value("${audit.log.max-entries:10000}")
    private int maxEntries;
    
    @Transactional
    public void logAction(String action, String entityName, String entityId, 
                         Map<String, Object> oldValue, Map<String, Object> newValue) {
        AuditLog log = new AuditLog();
        log.setAction(action);
        log.setEntityName(entityName);
        log.setEntityId(entityId);
        log.setOldValue(oldValue != null ? oldValue.toString() : null);
        log.setNewValue(newValue != null ? newValue.toString() : null);
        
        // Get current user details
        JwtUserDetails userDetails = (JwtUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        log.setUsername(userDetails.getUsername());
        
        // Get request details
        // TODO: Implement request details retrieval
        log.setIpAddress("127.0.0.1"); // Replace with actual IP
        log.setUserAgent("Unknown"); // Replace with actual user agent
        
        log.setTimestamp(OffsetDateTime.now());
        
        // Check if we need to cleanup old logs
        cleanupOldLogs();
        
        auditLogRepository.save(log);
    }
    
    public List<AuditLog> getEntityHistory(String entityName, String entityId) {
        return auditLogRepository.findByEntityNameAndEntityId(entityName, entityId);
    }
    
    public List<AuditLog> getUserActivity(String username, int days) {
        OffsetDateTime startDate = OffsetDateTime.now().minusDays(days);
        return auditLogRepository.findByUsernameAndTimestampBetween(username, startDate, OffsetDateTime.now());
    }
    
    public List<AuditLog> getRecentLogs(int hours) {
        OffsetDateTime startDate = OffsetDateTime.now().minusHours(hours);
        return auditLogRepository.findRecentLogs(startDate, OffsetDateTime.now());
    }
    
    public List<AuditLog> getLogsByAction(String action, int hours) {
        OffsetDateTime startDate = OffsetDateTime.now().minusHours(hours);
        return auditLogRepository.findByActionAndTimestampBetween(action, startDate, OffsetDateTime.now());
    }
    
    @Scheduled(fixedRate = 3600000) // Run every hour
    private void cleanupOldLogs() {
        OffsetDateTime cutoff = OffsetDateTime.now().minusDays(retentionDays);
        auditLogRepository.deleteByTimestampBefore(cutoff);
    }
    
    @Scheduled(fixedRate = 3600000) // Run every hour
    private void cleanupExcessLogs() {
        long currentCount = auditLogRepository.count();
        if (currentCount > maxEntries) {
            long excess = currentCount - maxEntries;
            auditLogRepository.deleteOldestLogs(excess);
        }
    }
    
    public List<AuditLog> searchLogs(String searchTerm, int hours) {
        OffsetDateTime startDate = OffsetDateTime.now().minusHours(hours);
        return auditLogRepository.searchLogs(searchTerm, startDate, OffsetDateTime.now());
    }
    
    public Map<String, Long> getActionCounts(int hours) {
        OffsetDateTime startDate = OffsetDateTime.now().minusHours(hours);
        return auditLogRepository.getActionCounts(startDate, OffsetDateTime.now());
    }
    
    public Map<String, Long> getUserActivityCounts(int hours) {
        OffsetDateTime startDate = OffsetDateTime.now().minusHours(hours);
        return auditLogRepository.getUserActivityCounts(startDate, OffsetDateTime.now());
    }
}
