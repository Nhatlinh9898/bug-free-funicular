package com.embc.aiblockchain.repository.payroll;

import com.embc.aiblockchain.model.payroll.LeaveRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    
    List<LeaveRequest> findByEmployeeIdAndStartDateBetween(Long employeeId, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT lr FROM LeaveRequest lr WHERE " +
           "(:employeeId IS NULL OR lr.employee.id = :employeeId) " +
           "AND (:startDate IS NULL OR lr.startDate >= :startDate) " +
           "AND (:endDate IS NULL OR lr.endDate <= :endDate) " +
           "AND (:status IS NULL OR lr.status = com.embc.aiblockchain.model.payroll.LeaveRequest$LeaveStatus.valueOf(:status)) " +
           "AND (:leaveType IS NULL OR lr.leaveType = com.embc.aiblockchain.model.payroll.LeaveRequest$LeaveType.valueOf(:leaveType))")
    Page<LeaveRequest> findWithFilters(
        @Param("employeeId") Long employeeId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        @Param("status") String status,
        @Param("leaveType") String leaveType,
        Pageable pageable
    );
    
    @Query("SELECT COALESCE(SUM(DATEDIFF(DAY, lr.startDate, lr.endDate) + 1), 0) " +
           "FROM LeaveRequest lr " +
           "WHERE lr.employee.id = :employeeId " +
           "AND lr.status = 'APPROVED' " +
           "AND lr.leaveType = :leaveType " +
           "AND EXTRACT(YEAR FROM lr.startDate) = :year")
    int countApprovedLeaveDaysByTypeAndYear(
        @Param("employeeId") Long employeeId,
        @Param("leaveType") LeaveRequest.LeaveType leaveType,
        @Param("year") int year
    );
    
    @Query("SELECT lr FROM LeaveRequest lr WHERE " +
           "lr.status = 'PENDING' AND " +
           "lr.employee.department.id = :departmentId")
    Page<LeaveRequest> findPendingByDepartment(
        @Param("departmentId") Long departmentId,
        Pageable pageable
    );
}
