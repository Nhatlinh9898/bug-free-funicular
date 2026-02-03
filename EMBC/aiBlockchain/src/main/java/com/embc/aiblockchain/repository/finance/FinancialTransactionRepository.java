package com.embc.aiblockchain.repository.finance;

import com.embc.aiblockchain.model.finance.FinancialTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface FinancialTransactionRepository extends JpaRepository<FinancialTransaction, Long> {
    
    @Query("SELECT t FROM FinancialTransaction t WHERE " +
           "(:accountId IS NULL OR t.account.id = :accountId) AND " +
           "(:startDate IS NULL OR t.transactionDate >= :startDate) AND " +
           "(:endDate IS NULL OR t.transactionDate <= :endDate) AND " +
           "(:transactionType IS NULL OR t.transactionType = :transactionType) " +
           "ORDER BY t.transactionDate DESC, t.id DESC")
    Page<FinancialTransaction> searchTransactions(
        @Param("accountId") Long accountId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        @Param("transactionType") FinancialTransaction.TransactionType transactionType,
        Pageable pageable
    );
    
    @Query("SELECT t FROM FinancialTransaction t WHERE " +
           "t.account.id = :accountId AND " +
           "t.transactionDate BETWEEN :startDate AND :endDate " +
           "ORDER BY t.transactionDate, t.id")
    List<FinancialTransaction> findAccountStatement(
        @Param("accountId") Long accountId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT t.transactionType, SUM(t.amount) as total " +
           "FROM FinancialTransaction t " +
           "WHERE t.transactionDate BETWEEN :startDate AND :endDate " +
           "GROUP BY t.transactionType")
    List<Object[]> getTransactionSummaryByType(
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT a.accountType, SUM(t.amount) as total " +
           "FROM FinancialTransaction t " +
           "JOIN t.account a " +
           "WHERE t.transactionDate BETWEEN :startDate AND :endDate " +
           "AND a.accountType IN :accountTypes " +
           "GROUP BY a.accountType")
    List<Object[]> getAccountTypeSummary(
        @Param("accountTypes") List<Account.AccountType> accountTypes,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT t FROM FinancialTransaction t WHERE " +
           "t.referenceNumber = :referenceNumber AND " +
           "t.transactionType = :transactionType")
    List<FinancialTransaction> findByReferenceAndType(
        @Param("referenceNumber") String referenceNumber,
        @Param("transactionType") FinancialTransaction.TransactionType transactionType
    );
}
