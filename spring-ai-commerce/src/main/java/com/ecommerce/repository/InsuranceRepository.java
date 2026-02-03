package com.ecommerce.repository;

import com.ecommerce.model.Insurance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InsuranceRepository extends JpaRepository<Insurance, Long> {
    List<Insurance> findByUserId(Long userId);
    List<Insurance> findByStatus(String status);
    List<Insurance> findByType(String type);
    Insurance findByInsuranceId(String insuranceId);
    List<Insurance> findByStartDateBetween(java.time.LocalDateTime start, java.time.LocalDateTime end);
}
