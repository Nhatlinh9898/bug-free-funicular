package com.embc.aiblockchain.repository.erp;

import com.embc.aiblockchain.model.erp.Employee;
import com.embc.aiblockchain.model.erp.EmployeeSalary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeSalaryRepository extends JpaRepository<EmployeeSalary, Long> {
    
    Optional<EmployeeSalary> findBySalaryCode(String salaryCode);
    
    List<EmployeeSalary> findByEmployee(Employee employee);
    
    List<EmployeeSalary> findByEmployeeId(Long employeeId);
    
    @Query("SELECT s FROM EmployeeSalary s WHERE s.employee.id = :employeeId AND s.active = true")
    Optional<EmployeeSalary> findActiveSalary(@Param("employeeId") Long employeeId);
    
    @Query("SELECT s FROM EmployeeSalary s WHERE s.employee.id = :employeeId " +
           "ORDER BY s.effectiveDate DESC")
    List<EmployeeSalary> findSalaryHistory(@Param("employeeId") Long employeeId);
    
    @Query("SELECT s FROM EmployeeSalary s WHERE s.employee.department.id = :departmentId AND s.active = true")
    List<EmployeeSalary> findActiveSalariesByDepartment(@Param("departmentId") Long departmentId);
    
    @Query("SELECT s FROM EmployeeSalary s WHERE " +
           "s.employee.id = :employeeId AND " +
           "s.effectiveDate <= :date " +
           "ORDER BY s.effectiveDate DESC")
    List<EmployeeSalary> findSalariesUpToDate(
        @Param("employeeId") Long employeeId,
        @Param("date") LocalDate date
    );
    
    @Query("SELECT s FROM EmployeeSalary s WHERE " +
           "s.employee.id = :employeeId AND " +
           "s.effectiveDate BETWEEN :startDate AND :endDate " +
           "ORDER BY s.effectiveDate")
    List<EmployeeSalary> findSalariesInDateRange(
        @Param("employeeId") Long employeeId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT s FROM EmployeeSalary s WHERE " +
           "s.employee.department.id = :departmentId AND " +
           "s.effectiveDate BETWEEN :startDate AND :endDate " +
           "ORDER BY s.employee.employeeCode, s.effectiveDate")
    List<EmployeeSalary> findDepartmentSalariesInDateRange(
        @Param("departmentId") Long departmentId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT AVG(s.baseSalary) FROM EmployeeSalary s WHERE " +
           "s.employee.department.id = :departmentId AND s.active = true")
    BigDecimal findAverageSalaryByDepartment(@Param("departmentId") Long departmentId);
    
    @Query("SELECT AVG(s.baseSalary) FROM EmployeeSalary s WHERE " +
           "s.employee.position.id = :positionId AND s.active = true")
    BigDecimal findAverageSalaryByPosition(@Param("positionId") Long positionId);
    
    @Query("SELECT s FROM EmployeeSalary s WHERE " +
           "s.baseSalary BETWEEN :minSalary AND :maxSalary AND " +
           "s.employee.department.id = :departmentId AND " +
           "s.active = true")
    List<EmployeeSalary> findSalariesInRangeByDepartment(
        @Param("departmentId") Long departmentId,
        @Param("minSalary") BigDecimal minSalary,
        @Param("maxSalary") BigDecimal maxSalary
    );
    
    @Query("SELECT s FROM EmployeeSalary s WHERE " +
           "s.baseSalary < :minSalary AND " +
           "s.employee.department.id = :departmentId AND " +
           "s.active = true")
    List<EmployeeSalary> findSalariesBelowMinByDepartment(
        @Param("departmentId") Long departmentId,
        @Param("minSalary") BigDecimal minSalary
    );
    
    @Query("SELECT s FROM EmployeeSalary s WHERE " +
           "s.baseSalary > :maxSalary AND " +
           "s.employee.department.id = :departmentId AND " +
           "s.active = true")
    List<EmployeeSalary> findSalariesAboveMaxByDepartment(
        @Param("departmentId") Long departmentId,
        @Param("maxSalary") BigDecimal maxSalary
    );
    
    @Query("SELECT s FROM EmployeeSalary s WHERE " +
           "s.employee.id = :employeeId AND " +
           "s.effectiveDate = (SELECT MAX(s2.effectiveDate) FROM EmployeeSalary s2 " +
           "WHERE s2.employee.id = :employeeId AND s2.effectiveDate <= :date)")
    Optional<EmployeeSalary> findSalaryAsOfDate(
        @Param("employeeId") Long employeeId,
        @Param("date") LocalDate date
    );
    
    @Query("SELECT s FROM EmployeeSalary s WHERE " +
           "s.employee.id = :employeeId AND " +
           "s.effectiveDate = (SELECT MAX(s2.effectiveDate) FROM EmployeeSalary s2 " +
           "WHERE s2.employee.id = :employeeId AND s2.effectiveDate <= CURRENT_DATE)")
    Optional<EmployeeSalary> findCurrentSalary(@Param("employeeId") Long employeeId);
    
    @Query("SELECT s FROM EmployeeSalary s WHERE " +
           "s.employee.id = :employeeId AND " +
           "s.effectiveDate = (SELECT MIN(s2.effectiveDate) FROM EmployeeSalary s2 " +
           "WHERE s2.employee.id = :employeeId)")
    Optional<EmployeeSalary> findFirstSalary(@Param("employeeId") Long employeeId);
    
    @Query("SELECT s FROM EmployeeSalary s WHERE " +
           "s.employee.id = :employeeId AND " +
           "s.effectiveDate = (SELECT MAX(s2.effectiveDate) FROM EmployeeSalary s2 " +
           "WHERE s2.employee.id = :employeeId AND s2.effectiveDate < :date)")
    Optional<EmployeeSalary> findPreviousSalary(
        @Param("employeeId") Long employeeId,
        @Param("date") LocalDate date
    );
    
    @Query("SELECT s FROM EmployeeSalary s WHERE " +
           "s.employee.id = :employeeId AND " +
           "s.effectiveDate > :date " +
           "ORDER BY s.effectiveDate ASC")
    List<EmployeeSalary> findFutureSalaries(
        @Param("employeeId") Long employeeId,
        @Param("date") LocalDate date
    );
    
    @Query("SELECT COUNT(s) > 0 FROM EmployeeSalary s WHERE " +
           "s.employee.id = :employeeId AND " +
           "s.effectiveDate = :effectiveDate")
    boolean existsByEmployeeAndEffectiveDate(
        @Param("employeeId") Long employeeId,
        @Param("effectiveDate") LocalDate effectiveDate
    );
}
