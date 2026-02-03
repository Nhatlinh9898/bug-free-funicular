package com.embc.aiblockchain.service.inventory;

import com.embc.aiblockchain.model.inventory.InventoryItem;
import com.embc.aiblockchain.model.inventory.InventoryTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface InventoryService {
    
    // Inventory Item Management
    InventoryItem createItem(InventoryItem item, Long createdBy);
    InventoryItem updateItem(Long id, InventoryItem item, Long updatedBy);
    void deleteItem(Long id);
    InventoryItem getItemById(Long id);
    InventoryItem getItemBySku(String sku);
    Page<InventoryItem> searchItems(String searchTerm, String category, Boolean isActive, Pageable pageable);
    List<InventoryItem> getLowStockItems();
    List<InventoryItem> getOutOfStockItems();
    
    // Inventory Transactions
    InventoryTransaction recordTransaction(InventoryTransaction transaction, Long performedBy);
    Page<InventoryTransaction> getItemTransactions(Long itemId, LocalDateTime startDate, 
                                                 LocalDateTime endDate, 
                                                 InventoryTransaction.TransactionType type, 
                                                 Pageable pageable);
    
    // Inventory Adjustments
    void adjustInventory(Long itemId, int quantity, String reason, String reference, Long performedBy);
    void transferInventory(Long fromItemId, Long toItemId, int quantity, String reference, Long performedBy);
    
    // Reporting
    Map<String, Object> getInventorySummary();
    Map<String, Object> getCategorySummary(String category, LocalDateTime startDate, LocalDateTime endDate);
    List<Map<String, Object>> getInventoryValuation();
    
    // Helper Methods
    int getCurrentStockLevel(Long itemId);
    BigDecimal getInventoryValue();
    BigDecimal getCategoryValue(String category);
}
