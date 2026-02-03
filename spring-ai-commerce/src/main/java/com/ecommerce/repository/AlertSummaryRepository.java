package com.ecommerce.repository;

import com.ecommerce.model.AlertSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertSummaryRepository extends JpaRepository<AlertSummary, Long> {
    List<AlertSummary> findBySummaryId(String summaryId);
    
    List<AlertSummary> findByStatus(String status);
    
    List<AlertSummary> findByPriority(String priority);
    
    List<AlertSummary> findByCategory(String category);
    
    List<AlertSummary> findByAssignedTo(String assignedTo);
    
    List<AlertSummary> findByDepartment(String department);
    
    List<AlertSummary> findByStatusAndPriority(
            String status,
            String priority
    );
    
    List<AlertSummary> findByStatusAndCategory(
            String status,
            String category
    );
}
