package com.ecommerce.repository;

import com.ecommerce.model.UserActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.OffsetDateTime;
import java.util.List;

@Repository
public interface UserActivityRepository extends JpaRepository<UserActivity, Long> {
    List<UserActivity> findByUserId(String userId);
    
    List<UserActivity> findByUsername(String username);
    
    List<UserActivity> findByAction(String action);
    
    List<UserActivity> findByResourceType(String resourceType);
    
    List<UserActivity> findByResourceId(String resourceId);
    
    List<UserActivity> findByTimestampBetween(OffsetDateTime start, OffsetDateTime end);
    
    List<UserActivity> findByIpAddress(String ipAddress);
    
    List<UserActivity> findByStatus(String status);
    
    List<UserActivity> findByRole(String role);
    
    List<UserActivity> findByDepartment(String department);
    
    List<UserActivity> findByProject(String project);
    
    List<UserActivity> findByEnvironment(String environment);
    
    List<UserActivity> findByApplication(String application);
    
    List<UserActivity> findByComplianceStatus(String complianceStatus);
    
    @Query("SELECT ua FROM UserActivity ua WHERE ua.userId = :userId AND ua.timestamp >= :start AND ua.timestamp <= :end")
    List<UserActivity> findUserActivitiesByUserIdAndDateRange(
            @Param("userId") String userId,
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end);
    
    @Query("SELECT ua FROM UserActivity ua WHERE ua.complianceStatus = 'VIOLATION' AND ua.timestamp >= :start AND ua.timestamp <= :end")
    List<UserActivity> findComplianceViolationsByDateRange(
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end);
    
    @Query("SELECT ua FROM UserActivity ua WHERE ua.role = :role AND ua.action = :action AND ua.timestamp >= :start AND ua.timestamp <= :end")
    List<UserActivity> findActivitiesByRoleAndActionAndDateRange(
            @Param("role") String role,
            @Param("action") String action,
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end);
    
    @Query("SELECT ua FROM UserActivity ua WHERE ua.ipAddress IN :ipAddresses AND ua.timestamp >= :start AND ua.timestamp <= :end")
    List<UserActivity> findActivitiesByIpAddressesAndDateRange(
            @Param("ipAddresses") List<String> ipAddresses,
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end);
}
