package com.ecommerce.logistics.monitoring.repository;

import com.ecommerce.logistics.monitoring.model.Metric;
import com.ecommerce.logistics.monitoring.model.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MonitorRepository extends JpaRepository<Metric, Long> {
    
    // Metric queries
    List<Metric> findByTypeAndTimestampBetween(String type, Long startTime, Long endTime);
    List<Metric> findByTypeAndStatus(String type, String status);
    Optional<Metric> findTopByTypeOrderByTimestampDesc(String type);
    
    // Alert queries
    List<Alert> findByTypeAndStatus(String type, String status);
    List<Alert> findByTimestampBetween(Long startTime, Long endTime);
    List<Alert> findByAcknowledgedFalse();
    
    // Performance queries
    List<Metric> findByTypeAndTag(String type, String tag);
    List<Metric> findByTypeAndValueGreaterThan(String type, double threshold);
    
    // Aggregation queries
    List<Metric> findByTypeAndTimestampBetweenGroupByTag(String type, Long startTime, Long endTime);
    List<Metric> findByTypeAndTimestampBetweenOrderByValueDesc(String type, Long startTime, Long endTime);
    
    // Maintenance queries
    List<Metric> findByTimestampBefore(Long timestamp);
    List<Alert> findByTimestampBefore(Long timestamp);
}
