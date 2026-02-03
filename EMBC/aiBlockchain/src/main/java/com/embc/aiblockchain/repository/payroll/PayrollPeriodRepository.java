package com.embc.aiblockchain.repository.payroll;

import com.embc.aiblockchain.model.payroll.PayrollPeriod;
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
public interface PayrollPeriodRepository extends JpaRepository<PayrollPeriod, Long> {
    
    @Query("SELECT pp FROM PayrollPeriod pp " +
           "WHERE (:status IS NULL OR pp.status = com.embc.aiblockchain.model.payroll.PayrollPeriod$PayrollStatus.valueOf(:status)) " +
           "AND (:startDate IS NULL OR pp.startDate >= :startDate) " +
           "AND (:endDate IS NULL OR pp.endDate <= :endDate) " +
           "ORDER BY pp.startDate DESC")
    Page<PayrollPeriod> findWithFilters(
        @Param("status") String status,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        Pageable pageable
    );
    
    @Query("SELECT pp FROM PayrollPeriod pp " +
           "WHERE :date BETWEEN pp.startDate AND pp.endDate")
    Optional<PayrollPeriod> findByDate(@Param("date") LocalDate date);
    
    @Query("SELECT pp FROM PayrollPeriod pp " +
           "WHERE pp.startDate <= :endDate AND pp.endDate >= :startDate")
    List<PayrollPeriod> findOverlappingPeriods(
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT pp FROM PayrollPeriod pp " +
           "WHERE pp.status = 'COMPLETED' " +
           "AND pp.endDate < CURRENT_DATE " +
           "ORDER BY pp.endDate DESC")
    Page<PayrollPeriod> findCompletedPeriods(Pageable pageable);
    
    @Query("SELECT COUNT(pp) > 0 FROM PayrollPeriod pp " +
           "WHERE ((:startDate BETWEEN pp.startDate AND pp.endDate) " +
           "OR (:endDate BETWEEN pp.startDate AND pp.endDate) " +
           "OR (pp.startDate BETWEEN :startDate AND :endDate)) " +
           "AND (:excludeId IS NULL OR pp.id != :excludeId)")
    boolean existsOverlappingPeriod(
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        @Param("excludeId") Long excludeId
    );
}
