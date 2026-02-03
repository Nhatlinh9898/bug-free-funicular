package com.ecommerce.repository;

import com.ecommerce.model.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByStatus(Alert.AlertStatus status);
    List<Alert> findBySeverity(Alert.AlertSeverity severity);
    List<Alert> findByType(Alert.AlertType type);
    List<Alert> findByAffectedNode(String node);
    
    @Query("SELECT a FROM Alert a WHERE a.detectedAt >= :timestamp")
    List<Alert> findRecentAlerts(@Param("timestamp") LocalDateTime timestamp);
    
    @Query("SELECT COUNT(a) FROM Alert a WHERE a.status = :status")
    Long countByStatus(@Param("status") Alert.AlertStatus status);
    
    @Query("SELECT COUNT(a) FROM Alert a WHERE a.severity = :severity")
    Long countBySeverity(@Param("severity") Alert.AlertSeverity severity);
    
    @Query("SELECT a FROM Alert a ORDER BY a.detectedAt DESC")
    List<Alert> findLatestAlerts();
    
    @Query("SELECT a FROM Alert a WHERE a.resolvedAt IS NULL ORDER BY a.detectedAt ASC")
    List<Alert> findUnresolvedAlerts();
}
