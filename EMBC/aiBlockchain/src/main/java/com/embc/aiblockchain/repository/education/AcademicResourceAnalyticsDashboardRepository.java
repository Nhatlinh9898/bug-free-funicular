package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsDashboard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceAnalyticsDashboardRepository extends JpaRepository<AcademicResourceAnalyticsDashboard, Long> {
    Optional<AcademicResourceAnalyticsDashboard> findByResourceId(Long resourceId);
    List<AcademicResourceAnalyticsDashboard> findByDashboardDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceAnalyticsDashboard> findByStatus(String status);
    List<AcademicResourceAnalyticsDashboard> findByResourceType(String resourceType);
}
