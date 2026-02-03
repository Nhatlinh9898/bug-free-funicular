package com.embc.aiblockchain.repository.payroll;

import com.embc.aiblockchain.model.payroll.EmployeeTimekeeping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface EmployeeTimekeepingRepository extends JpaRepository<EmployeeTimekeeping, Long>, JpaSpecificationExecutor<EmployeeTimekeeping> {
    
    List<EmployeeTimekeeping> findByEmployeeIdAndWorkDateBetween(Long employeeId, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT et FROM EmployeeTimekeeping et WHERE et.employee.id = :employeeId " +
           "AND et.workDate BETWEEN :startDate AND :endDate " +
           "ORDER BY et.workDate DESC")
    Page<EmployeeTimekeeping> findByEmployeeAndDateRange(
        @Param("employeeId") Long employeeId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        Pageable pageable
    );
    
    boolean existsByEmployeeIdAndWorkDate(Long employeeId, LocalDate workDate);
    
    boolean existsByEmployeeIdAndWorkDateAndCheckInTimeNotNull(Long employeeId, LocalDate workDate);
    
    @Query("SELECT et FROM EmployeeTimekeeping et " +
           "WHERE et.employee.id = :employeeId " +
           "AND et.workDate = :workDate " +
           "AND et.checkInTime IS NOT NULL")
    Optional<EmployeeTimekeeping> findByEmployeeIdAndWorkDateAndCheckInTimeNotNull(
        @Param("employeeId") Long employeeId,
        @Param("workDate") LocalDate workDate
    );
    
    @Query("SELECT et FROM EmployeeTimekeeping et WHERE " +
           "(:employeeId IS NULL OR et.employee.id = :employeeId) " +
           "AND (:startDate IS NULL OR et.workDate >= :startDate) " +
           "AND (:endDate IS NULL OR et.workDate <= :endDate) " +
           "AND (:status IS NULL OR et.status = com.embc.aiblockchain.model.payroll.EmployeeTimekeeping$TimekeepingStatus.valueOf(:status))")
    Page<EmployeeTimekeeping> findWithFilters(
        @Param("employeeId") Long employeeId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        @Param("status") String status,
        Pageable pageable
    );
    
    @Query("SELECT COUNT(et) FROM EmployeeTimekeeping et WHERE et.employee.id = :employeeId " +
           "AND et.workDate BETWEEN :startDate AND :endDate " +
           "AND et.status = 'ON_TIME'")
    long countOnTimeDays(
        @Param("employeeId") Long employeeId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT COUNT(et) FROM EmployeeTimekeeping et WHERE et.employee.id = :employeeId " +
           "AND et.workDate BETWEEN :startDate AND :endDate " +
           "AND et.status = 'LATE'")
    long countLateDays(
        @Param("employeeId") Long employeeId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT COUNT(et) FROM EmployeeTimekeeping et WHERE et.employee.id = :employeeId " +
           "AND et.workDate BETWEEN :startDate AND :endDate " +
           "AND et.status = 'EARLY_LEAVE'")
    long countEarlyLeaveDays(
        @Param("employeeId") Long employeeId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
}
