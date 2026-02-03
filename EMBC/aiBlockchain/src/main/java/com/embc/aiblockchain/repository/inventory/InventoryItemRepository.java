package com.embc.aiblockchain.repository.inventory;

import com.embc.aiblockchain.model.inventory.InventoryItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {
    
    Optional<InventoryItem> findBySku(String sku);
    
    List<InventoryItem> findByCategory(String category);
    
    @Query("SELECT i FROM InventoryItem i WHERE " +
           "(:searchTerm IS NULL OR " +
           "LOWER(i.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(i.sku) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(i.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND (:category IS NULL OR i.category = :category) " +
           "AND (i.isActive = :isActive OR :isActive IS NULL)")
    Page<InventoryItem> search(
        @Param("searchTerm") String searchTerm,
        @Param("category") String category,
        @Param("isActive") Boolean isActive,
        Pageable pageable
    );
    
    @Query("SELECT i FROM InventoryItem i WHERE i.currentQuantity <= i.reorderLevel AND i.isActive = true")
    List<InventoryItem> findItemsBelowReorderLevel();
    
    @Query("SELECT i FROM InventoryItem i WHERE i.currentQuantity = 0 AND i.isActive = true")
    List<InventoryItem> findOutOfStockItems();
    
    @Query("SELECT i.category, COUNT(i) as count, SUM(i.currentQuantity * i.unitPrice) as totalValue " +
           "FROM InventoryItem i WHERE i.isActive = true GROUP BY i.category")
    List<Object[]> getInventorySummaryByCategory();
}
