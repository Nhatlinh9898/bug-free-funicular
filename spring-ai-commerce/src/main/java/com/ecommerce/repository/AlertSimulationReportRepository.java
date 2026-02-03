package com.ecommerce.repository;

import com.ecommerce.model.AlertSimulationReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertSimulationReportRepository extends JpaRepository<AlertSimulationReport, Long> {
    List<AlertSimulationReport> findBySimulationId(String simulationId);
    
    List<AlertSimulationReport> findByCategoryAndStatus(
            String category,
            String status
    );
    
    List<AlertSimulationReport> findBySeverityAndStatus(
            String severity,
            String status
    );
    
    List<AlertSimulationReport> findByDepartmentAndStatus(
            String department,
            String status
    );
    
    List<AlertSimulationReport> findByRoleAndStatus(
            String role,
            String status
    );
    
    List<AlertSimulationReport> findByFormat(String format);
    
    List<AlertSimulationReport> findByStatus(String status);
    
    AlertSimulationReport findByName(String name);
    
    List<AlertSimulationReport> findByCreatedAtBetween(
            OffsetDateTime start,
            OffsetDateTime end
    );
}
