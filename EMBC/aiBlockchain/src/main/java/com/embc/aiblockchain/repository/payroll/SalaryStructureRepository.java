package com.embc.aiblockchain.repository.payroll;

import com.embc.aiblockchain.model.payroll.SalaryStructure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SalaryStructureRepository extends JpaRepository<SalaryStructure, Long> {
    
    @Query("SELECT ss FROM SalaryStructure ss " +
           "WHERE ss.employee.id = :employeeId " +
           "AND (ss.effectiveTo IS NULL OR ss.effectiveTo >= :date) " +
           "AND ss.effectiveFrom <= :date " +
           "ORDER BY ss.effectiveFrom DESC")
    List<SalaryStructure> findEffectiveForEmployee(
        @Param("employeeId") Long employeeId,
        @Param("date") LocalDate date
    );
    
    @Query("SELECT ss FROM SalaryStructure ss " +
           "WHERE ss.employee.id = :employeeId " +
           "AND ss.effectiveFrom <= :endDate " +
           "AND (ss.effectiveTo IS NULL OR ss.effectiveTo >= :startDate) " +
           "ORDER BY ss.effectiveFrom")
    List<SalaryStructure> findInRangeForEmployee(
        @Param("employeeId") Long employeeId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT ss FROM SalaryStructure ss " +
           "WHERE ss.employee.id = :employeeId " +
           "ORDER BY ss.effectiveFrom DESC")
    List<SalaryStructure> findByEmployeeId(@Param("employeeId") Long employeeId);
    
    @Query("SELECT ss FROM SalaryStructure ss " +
           "WHERE ss.employee.id = :employeeId " +
           "AND ss.effectiveFrom <= :date " +
           "AND (ss.effectiveTo IS NULL OR ss.effectiveTo >= :date) " +
           "ORDER BY ss.effectiveFrom DESC")
    Optional<SalaryStructure> findCurrentForEmployee(
        @Param("employeeId") Long employeeId,
        @Param("date") LocalDate date
    );
}
