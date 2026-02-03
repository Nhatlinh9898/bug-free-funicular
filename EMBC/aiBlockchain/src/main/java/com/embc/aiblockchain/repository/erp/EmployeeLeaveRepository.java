package com.embc.aiblockchain.repository.erp;

import com.embc.aiblockchain.model.erp.Employee;
import com.embc.aiblockchain.model.erp.EmployeeLeave;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface EmployeeLeaveRepository extends JpaRepository<EmployeeLeave, Long> {
    
    List<EmployeeLeave> findByEmployee(Employee employee);
    
    List<EmployeeLeave> findByEmployeeId(Long employeeId);
    
    @Query("SELECT l FROM EmployeeLeave l WHERE l.employee.id = :employeeId AND " +
           "YEAR(l.startDate) = :year")
    List<EmployeeLeave> findByEmployeeAndYear(
        @Param("employeeId") Long employeeId,
        @Param("year") int year
    );
    
    @Query("SELECT l FROM EmployeeLeave l WHERE " +
           "l.employee.id = :employeeId AND " +
           "((l.startDate BETWEEN :startDate AND :endDate) OR " +
           "(l.endDate BETWEEN :startDate AND :endDate) OR " +
           "(l.startDate <= :startDate AND l.endDate >= :endDate))")
    List<EmployeeLeave> findOverlappingLeaves(
        @Param("employeeId") Long employeeId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT l FROM EmployeeLeave l WHERE " +
           "l.employee.department.id = :departmentId AND " +
           "l.status = 'PENDING'")
    List<EmployeeLeave> findPendingLeavesByDepartment(@Param("departmentId") Long departmentId);
    
    @Query("SELECT l FROM EmployeeLeave l WHERE " +
           "l.employee.manager.id = :managerId AND " +
           "l.status = 'PENDING'")
    List<EmployeeLeave> findPendingLeavesForApproval(@Param("managerId") Long managerId);
    
    @Query("SELECT l FROM EmployeeLeave l WHERE " +
           "l.employee.id = :employeeId AND " +
           "l.leaveType = 'ANNUAL_LEAVE' AND " +
           "YEAR(l.startDate) = :year AND " +
           "l.status = 'APPROVED'")
    List<EmployeeLeave> findApprovedAnnualLeaves(
        @Param("employeeId") Long employeeId,
        @Param("year") int year
    );
    
    @Query("SELECT COALESCE(SUM(l.numberOfDays), 0) FROM EmployeeLeave l WHERE " +
           "l.employee.id = :employeeId AND " +
           "l.leaveType = 'ANNUAL_LEAVE' AND " +
           "YEAR(l.startDate) = :year AND " +
           "l.status = 'APPROVED'")
    Double countApprovedAnnualLeaveDays(
        @Param("employeeId") Long employeeId,
        @Param("year") int year
    );
    
    @Query("SELECT l FROM EmployeeLeave l WHERE " +
           "l.employee.id = :employeeId AND " +
           "l.leaveType = 'SICK_LEAVE' AND " +
           "YEAR(l.startDate) = :year AND " +
           "l.status = 'APPROVED'")
    List<EmployeeLeave> findApprovedSickLeaves(
        @Param("employeeId") Long employeeId,
        @Param("year") int year
    );
    
    @Query("SELECT COALESCE(SUM(l.numberOfDays), 0) FROM EmployeeLeave l WHERE " +
           "l.employee.id = :employeeId AND " +
           "l.leaveType = 'SICK_LEAVE' AND " +
           "YEAR(l.startDate) = :year AND " +
           "l.status = 'APPROVED'")
    Double countApprovedSickLeaveDays(
        @Param("employeeId") Long employeeId,
        @Param("year") int year
    );
    
    @Query("SELECT l FROM EmployeeLeave l WHERE " +
           "l.employee.department.id = :departmentId AND " +
           "((l.startDate BETWEEN :startDate AND :endDate) OR " +
           "(l.endDate BETWEEN :startDate AND :endDate) OR " +
           "(l.startDate <= :startDate AND l.endDate >= :endDate))")
    List<EmployeeLeave> findDepartmentLeavesInDateRange(
        @Param("departmentId") Long departmentId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT l FROM EmployeeLeave l WHERE " +
           "l.status = 'APPROVED' AND " +
           "((l.startDate BETWEEN :startDate AND :endDate) OR " +
           "(l.endDate BETWEEN :startDate AND :endDate) OR " +
           "(l.startDate <= :startDate AND l.endDate >= :endDate))")
    List<EmployeeLeave> findApprovedLeavesInDateRange(
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT l FROM EmployeeLeave l WHERE " +
           "l.employee.id = :employeeId AND " +
           "l.status = 'APPROVED' AND " +
           "((l.startDate BETWEEN :startDate AND :endDate) OR " +
           "(l.endDate BETWEEN :startDate AND :endDate) OR " +
           "(l.startDate <= :startDate AND l.endDate >= :endDate))")
    List<EmployeeLeave> findApprovedLeavesForEmployeeInDateRange(
        @Param("employeeId") Long employeeId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT l FROM EmployeeLeave l WHERE " +
           "l.employee.id = :employeeId AND " +
           "l.leaveType = :leaveType AND " +
           "((l.startDate BETWEEN :startDate AND :endDate) OR " +
           "(l.endDate BETWEEN :startDate AND :endDate) OR " +
           "(l.startDate <= :startDate AND l.endDate >= :endDate))")
    List<EmployeeLeave> findLeavesByTypeInDateRange(
        @Param("employeeId") Long employeeId,
        @Param("leaveType") EmployeeLeave.LeaveType leaveType,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT l FROM EmployeeLeave l WHERE " +
           "l.employee.id = :employeeId AND " +
           "l.status = 'APPROVED' AND " +
           "l.leaveType = 'ANNUAL_LEAVE' AND " +
           "YEAR(l.startDate) = :year")
    List<EmployeeLeave> findApprovedAnnualLeavesByYear(
        @Param("employeeId") Long employeeId,
        @Param("year") int year
    );
    
    @Query("SELECT l FROM EmployeeLeave l WHERE " +
           "l.employee.id = :employeeId AND " +
           "l.status = 'APPROVED' AND " +
           "l.leaveType = 'SICK_LEAVE' AND " +
           "YEAR(l.startDate) = :year")
    List<EmployeeLeave> findApprovedSickLeavesByYear(
        @Param("employeeId") Long employeeId,
        @Param("year") int year
    );
    
    @Query("SELECT l FROM EmployeeLeave l WHERE " +
           "l.employee.id = :employeeId AND " +
           "l.status = 'APPROVED' AND " +
           "l.leaveType = 'UNPAID_LEAVE' AND " +
           "YEAR(l.startDate) = :year")
    List<EmployeeLeave> findApprovedUnpaidLeavesByYear(
        @Param("employeeId") Long employeeId,
        @Param("year") int year
    );
    
    @Query("SELECT l FROM EmployeeLeave l WHERE " +
           "l.employee.id = :employeeId AND " +
           "l.status = 'APPROVED' AND " +
           "l.leaveType = 'MATERNITY_LEAVE' AND " +
           "YEAR(l.startDate) = :year")
    List<EmployeeLeave> findApprovedMaternityLeavesByYear(
        @Param("employeeId") Long employeeId,
        @Param("year") int year
    );
    
    @Query("SELECT l FROM EmployeeLeave l WHERE " +
           "l.employee.id = :employeeId AND " +
           "l.status = 'APPROVED' AND " +
           "l.leaveType = 'MARRIAGE_LEAVE' AND " +
           "YEAR(l.startDate) = :year")
    List<EmployeeLeave> findApprovedMarriageLeavesByYear(
        @Param("employeeId") Long employeeId,
        @Param("year") int year
    );
    
    @Query("SELECT l FROM EmployeeLeave l WHERE " +
           "l.employee.id = :employeeId AND " +
           "l.status = 'APPROVED' AND " +
           "l.leaveType = 'BEREAVEMENT_LEAVE' AND " +
           "YEAR(l.startDate) = :year")
    List<EmployeeLeave> findApprovedBereavementLeavesByYear(
        @Param("employeeId") Long employeeId,
        @Param("year") int year
    );
    
    @Query("SELECT l FROM EmployeeLeave l WHERE " +
           "l.employee.id = :employeeId AND " +
           "l.status = 'APPROVED' AND " +
           "l.leaveType = 'STUDY_LEAVE' AND " +
           "YEAR(l.startDate) = :year")
    List<EmployeeLeave> findApprovedStudyLeavesByYear(
        @Param("employeeId") Long employeeId,
        @Param("year") int year
    );
    
    @Query("SELECT l FROM EmployeeLeave l WHERE " +
           "l.employee.id = :employeeId AND " +
           "l.status = 'APPROVED' AND " +
           "l.leaveType = 'COMPASSIONATE_LEAVE' AND " +
           "YEAR(l.startDate) = :year")
    List<EmployeeLeave> findApprovedCompassionateLeavesByYear(
        @Param("employeeId") Long employeeId,
        @Param("year") int year
    );
    
    @Query("SELECT l FROM EmployeeLeave l WHERE " +
           "l.employee.id = :employeeId AND " +
           "l.status = 'APPROVED' AND " +
           "l.leaveType = 'OTHER' AND " +
           "YEAR(l.startDate) = :year")
    List<EmployeeLeave> findApprovedOtherLeavesByYear(
        @Param("employeeId") Long employeeId,
        @Param("year") int year
    );
}
