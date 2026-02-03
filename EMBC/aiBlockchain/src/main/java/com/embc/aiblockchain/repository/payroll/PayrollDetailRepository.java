package com.embc.aiblockchain.repository.payroll;

import com.embc.aiblockchain.model.payroll.PayrollDetail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PayrollDetailRepository extends JpaRepository<PayrollDetail, Long> {
    
    @Query("SELECT pd FROM PayrollDetail pd " +
           "WHERE pd.payrollPeriod.id = :periodId " +
           "AND (:employeeId IS NULL OR pd.employee.id = :employeeId) " +
           "AND (:status IS NULL OR pd.status = com.embc.aiblockchain.model.payroll.PayrollDetail$PayrollStatus.valueOf(:status))")
    Page<PayrollDetail> findByPeriodAndFilters(
        @Param("periodId") Long periodId,
        @Param("employeeId") Long employeeId,
        @Param("status") String status,
        Pageable pageable
    );
    
    @Query("SELECT pd FROM PayrollDetail pd " +
           "WHERE pd.employee.id = :employeeId " +
           "AND pd.payrollPeriod.startDate <= :endDate " +
           "AND pd.payrollPeriod.endDate >= :startDate " +
           "ORDER BY pd.payrollPeriod.endDate DESC")
    List<PayrollDetail> findByEmployeeAndDateRange(
        @Param("employeeId") Long employeeId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT pd FROM PayrollDetail pd " +
           "WHERE pd.employee.id = :employeeId " +
           "AND pd.payrollPeriod.id = :periodId")
    Optional<PayrollDetail> findByEmployeeAndPeriod(
        @Param("employeeId") Long employeeId,
        @Param("periodId") Long periodId
    );
    
    @Query("SELECT pd FROM PayrollDetail pd " +
           "WHERE pd.payrollPeriod.id = :periodId " +
           "AND pd.status = 'PAID'")
    List<PayrollDetail> findPaidByPeriod(@Param("periodId") Long periodId);
    
    @Query("SELECT pd FROM PayrollDetail pd " +
           "LEFT JOIN FETCH pd.employee e " +
           "LEFT JOIN FETCH e.department " +
           "LEFT JOIN FETCH pd.payrollPeriod " +
           "WHERE pd.id = :id")
    Optional<PayrollDetail> findByIdWithRelations(@Param("id") Long id);
    
    @Query("SELECT pd FROM PayrollDetail pd " +
           "JOIN pd.employee e " +
           "WHERE pd.payrollPeriod.id = :periodId " +
           "AND e.department.id = :departmentId")
    Page<PayrollDetail> findByPeriodAndDepartment(
        @Param("periodId") Long periodId,
        @Param("departmentId") Long departmentId,
        Pageable pageable
    );
    
    @Query("SELECT COALESCE(SUM(pd.netSalary), 0) FROM PayrollDetail pd " +
           "WHERE pd.payrollPeriod.id = :periodId")
    BigDecimal getTotalNetSalaryByPeriod(@Param("periodId") Long periodId);
    
    @Query("SELECT COUNT(pd) FROM PayrollDetail pd " +
           "WHERE pd.payrollPeriod.id = :periodId " +
           "AND pd.status = 'PAID'")
    int countPaidEmployeesByPeriod(@Param("periodId") Long periodId);
}
