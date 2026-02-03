package com.embc.aiblockchain.repository.inventory;

import com.embc.aiblockchain.model.inventory.InventoryItem;
import com.embc.aiblockchain.model.inventory.InventoryTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
    
    List<InventoryTransaction> findByItemIdOrderByTransactionDateDesc(Long itemId);
    
    @Query("SELECT t FROM InventoryTransaction t WHERE " +
           "t.item.id = :itemId AND " +
           "(:startDate IS NULL OR t.transactionDate >= :startDate) AND " +
           "(:endDate IS NULL OR t.transactionDate <= :endDate) AND " +
           "(:transactionType IS NULL OR t.transactionType = :transactionType) " +
           "ORDER BY t.transactionDate DESC")
    Page<InventoryTransaction> findItemTransactions(
        @Param("itemId") Long itemId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        @Param("transactionType") InventoryTransaction.TransactionType transactionType,
        Pageable pageable
    );
    
    @Query("SELECT t FROM InventoryTransaction t WHERE " +
           "(:itemId IS NULL OR t.item.id = :itemId) AND " +
           "(:startDate IS NULL OR t.transactionDate >= :startDate) AND " +
           "(:endDate IS NULL OR t.transactionDate <= :endDate) AND " +
           "(:transactionType IS NULL OR t.transactionType = :transactionType) " +
           "ORDER BY t.transactionDate DESC")
    Page<InventoryTransaction> searchTransactions(
        @Param("itemId") Long itemId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        @Param("transactionType") InventoryTransaction.TransactionType transactionType,
        Pageable pageable
    );
    
    @Query("SELECT t.item, SUM(CASE WHEN t.transactionType = 'PURCHASE' THEN t.quantity ELSE 0 END) as totalIn, " +
           "SUM(CASE WHEN t.transactionType = 'SALE' THEN t.quantity ELSE 0 END) as totalOut " +
           "FROM InventoryTransaction t " +
           "WHERE t.transactionDate BETWEEN :startDate AND :endDate " +
           "AND t.item.category = :category " +
           "GROUP BY t.item")
    List<Object[]> getCategoryMovementReport(
        @Param("category") String category,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
}
