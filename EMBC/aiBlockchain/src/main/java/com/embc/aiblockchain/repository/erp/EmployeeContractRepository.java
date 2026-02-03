package com.embc.aiblockchain.repository.erp;

import com.embc.aiblockchain.model.erp.Employee;
import com.embc.aiblockchain.model.erp.EmployeeContract;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeContractRepository extends JpaRepository<EmployeeContract, Long> {
    
    Optional<EmployeeContract> findByContractNumber(String contractNumber);
    
    List<EmployeeContract> findByEmployee(Employee employee);
    
    List<EmployeeContract> findByEmployeeId(Long employeeId);
    
    @Query("SELECT c FROM EmployeeContract c WHERE c.employee.id = :employeeId AND c.active = true")
    List<EmployeeContract> findActiveByEmployee(@Param("employeeId") Long employeeId);
    
    @Query("SELECT c FROM EmployeeContract c WHERE c.employee.id = :employeeId AND " +
           "c.contractType = 'INDEFINITE_TERM' AND c.active = true")
    Optional<EmployeeContract> findActiveIndefiniteTermContract(@Param("employeeId") Long employeeId);
    
    @Query("SELECT c FROM EmployeeContract c WHERE c.employee.id = :employeeId AND " +
           "c.contractType = 'PROBATION' AND c.active = true")
    Optional<EmployeeContract> findActiveProbationContract(@Param("employeeId") Long employeeId);
    
    @Query("SELECT c FROM EmployeeContract c WHERE c.employee.id = :employeeId AND " +
           "c.contractType = 'DEFINITE_TERM' AND c.active = true")
    List<EmployeeContract> findActiveDefiniteTermContracts(@Param("employeeId") Long employeeId);
    
    @Query("SELECT c FROM EmployeeContract c WHERE c.employee.id = :employeeId AND " +
           "c.startDate <= :date AND (c.endDate IS NULL OR c.endDate >= :date)")
    List<EmployeeContract> findValidContractsOnDate(
        @Param("employeeId") Long employeeId,
        @Param("date") LocalDate date
    );
    
    @Query("SELECT c FROM EmployeeContract c WHERE c.employee.department.id = :departmentId")
    List<EmployeeContract> findByDepartment(@Param("departmentId") Long departmentId);
    
    @Query("SELECT c FROM EmployeeContract c WHERE c.contractType = :contractType")
    List<EmployeeContract> findByContractType(
        @Param("contractType") EmployeeContract.ContractType contractType
    );
    
    @Query("SELECT c FROM EmployeeContract c WHERE " +
           "(c.startDate BETWEEN :startDate AND :endDate) OR " +
           "(c.endDate BETWEEN :startDate AND :endDate) OR " +
           "(c.startDate <= :startDate AND (c.endDate IS NULL OR c.endDate >= :endDate))")
    List<EmployeeContract> findContractsInDateRange(
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT c FROM EmployeeContract c WHERE c.employee.id = :employeeId AND " +
           "((c.startDate BETWEEN :startDate AND :endDate) OR " +
           "(c.endDate BETWEEN :startDate AND :endDate) OR " +
           "(c.startDate <= :startDate AND (c.endDate IS NULL OR c.endDate >= :endDate)))")
    List<EmployeeContract> findEmployeeContractsInDateRange(
        @Param("employeeId") Long employeeId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT c FROM EmployeeContract c WHERE c.employee.id = :employeeId AND c.active = true")
    Optional<EmployeeContract> findCurrentActiveContract(@Param("employeeId") Long employeeId);
    
    @Query("SELECT COUNT(c) > 0 FROM EmployeeContract c WHERE " +
           "c.employee.id = :employeeId AND c.active = true AND " +
           "((c.startDate <= :endDate) AND (c.endDate IS NULL OR c.endDate >= :startDate))")
    boolean hasActiveContractInPeriod(
        @Param("employeeId") Long employeeId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT c FROM EmployeeContract c WHERE c.employee.id = :employeeId " +
           "ORDER BY c.startDate DESC")
    List<EmployeeContract> findEmployeeContractHistory(@Param("employeeId") Long employeeId);
    
    @Query("SELECT c FROM EmployeeContract c WHERE c.endDate IS NOT NULL AND " +
           "c.endDate BETWEEN CURRENT_DATE AND :endDate")
    List<EmployeeContract> findContractsEndingSoon(@Param("endDate") LocalDate endDate);
    
    @Query("SELECT c FROM EmployeeContract c WHERE c.endDate IS NOT NULL AND " +
           "c.endDate BETWEEN CURRENT_DATE AND :endDate AND c.employee.department.id = :departmentId")
    List<EmployeeContract> findDepartmentContractsEndingSoon(
        @Param("departmentId") Long departmentId,
        @Param("endDate") LocalDate endDate
    );
}
