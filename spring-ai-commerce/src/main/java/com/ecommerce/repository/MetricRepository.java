package com.ecommerce.repository;

import com.ecommerce.model.Metric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface MetricRepository extends JpaRepository<Metric, Long> {
    List<Metric> findByNodeId(String nodeId);
    List<Metric> findByType(Metric.MetricType type);
    List<Metric> findByMetricName(String name);
    
    @Query("SELECT m FROM Metric m WHERE m.timestamp >= :start AND m.timestamp <= :end")
    List<Metric> findMetricsByTimeRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Query("SELECT m FROM Metric m WHERE m.nodeId = :nodeId AND m.timestamp >= :start AND m.timestamp <= :end")
    List<Metric> findNodeMetricsByTimeRange(@Param("nodeId") String nodeId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Query("SELECT m FROM Metric m WHERE m.type = :type AND m.timestamp >= :start AND m.timestamp <= :end")
    List<Metric> findTypeMetricsByTimeRange(@Param("type") Metric.MetricType type, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Query("SELECT AVG(m.value) FROM Metric m WHERE m.type = :type AND m.metricName = :name AND m.timestamp >= :start AND m.timestamp <= :end")
    Double findAverageMetricValue(@Param("type") Metric.MetricType type, @Param("name") String name, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Query("SELECT MAX(m.value) FROM Metric m WHERE m.type = :type AND m.metricName = :name AND m.timestamp >= :start AND m.timestamp <= :end")
    Double findMaxMetricValue(@Param("type") Metric.MetricType type, @Param("name") String name, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Query("SELECT MIN(m.value) FROM Metric m WHERE m.type = :type AND m.metricName = :name AND m.timestamp >= :start AND m.timestamp <= :end")
    Double findMinMetricValue(@Param("type") Metric.MetricType type, @Param("name") String name, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
