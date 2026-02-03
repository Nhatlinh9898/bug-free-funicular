package com.ecommerce.repository;

import com.ecommerce.model.AlertSimulation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertSimulationRepository extends JpaRepository<AlertSimulation, Long> {
    List<AlertSimulation> findByTypeAndEnabled(String type, boolean enabled);
    
    List<AlertSimulation> findByCategoryAndEnabled(String category, boolean enabled);
    
    List<AlertSimulation> findBySeverityAndEnabled(String severity, boolean enabled);
    
    List<AlertSimulation> findByDepartmentAndEnabled(String department, boolean enabled);
    
    List<AlertSimulation> findByRoleAndEnabled(String role, boolean enabled);
    
    AlertSimulation findByName(String name);
    
    List<AlertSimulation> findByStatus(String status);
    
    List<AlertSimulation> findByEnabledTrue();
}
