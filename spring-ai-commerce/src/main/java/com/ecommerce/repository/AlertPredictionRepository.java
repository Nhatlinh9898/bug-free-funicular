package com.ecommerce.repository;

import com.ecommerce.model.AlertPrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertPredictionRepository extends JpaRepository<AlertPrediction, Long> {
    List<AlertPrediction> findByModelTypeAndEnabled(String modelType, boolean enabled);
    
    List<AlertPrediction> findByCategoryAndEnabled(String category, boolean enabled);
    
    List<AlertPrediction> findBySeverityAndEnabled(String severity, boolean enabled);
    
    List<AlertPrediction> findByDepartmentAndEnabled(String department, boolean enabled);
    
    List<AlertPrediction> findByRoleAndEnabled(String role, boolean enabled);
    
    AlertPrediction findByName(String name);
    
    List<AlertPrediction> findByEnabledTrue();
}
