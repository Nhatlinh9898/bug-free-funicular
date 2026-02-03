package com.ecommerce.repository;

import com.ecommerce.model.AlertSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertScheduleRepository extends JpaRepository<AlertSchedule, Long> {
    List<AlertSchedule> findByTypeAndStatus(String type, String status);
    
    List<AlertSchedule> findByCategoryAndStatus(String category, String status);
    
    List<AlertSchedule> findBySeverityAndStatus(String severity, String status);
    
    List<AlertSchedule> findByDepartmentAndStatus(String department, String status);
    
    List<AlertSchedule> findByRoleAndStatus(String role, String status);
    
    List<AlertSchedule> findByNextRunTimeBefore(OffsetDateTime time);
    
    AlertSchedule findByName(String name);
    
    List<AlertSchedule> findByStatus(String status);
    
    List<AlertSchedule> findByEnabledTrue();
}
