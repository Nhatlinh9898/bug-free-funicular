package com.ecommerce.repository;

import com.ecommerce.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.OffsetDateTime;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    
    List<AuditLog> findByEntityNameAndEntityId(String entityName, String entityId);
    
    List<AuditLog> findByUsernameAndTimestampBetween(
            String username, 
            OffsetDateTime startDate, 
            OffsetDateTime endDate
    );
    
    @Query("""
        SELECT a FROM AuditLog a 
        WHERE a.timestamp >= :startDate 
        AND a.timestamp <= :endDate 
        AND a.entityName IN :entityNames
    """)
    List<AuditLog> findByEntityNamesAndTimestampBetween(
            List<String> entityNames,
            OffsetDateTime startDate,
            OffsetDateTime endDate
    );
    
    List<AuditLog> findByAction(String action);
    
    List<AuditLog> findByIpAddress(String ipAddress);
    
    @Query("""
        SELECT a FROM AuditLog a 
        WHERE a.timestamp >= :startDate 
        AND a.timestamp <= :endDate 
        ORDER BY a.timestamp DESC
    """)
    List<AuditLog> findRecentLogs(OffsetDateTime startDate, OffsetDateTime endDate);
}
