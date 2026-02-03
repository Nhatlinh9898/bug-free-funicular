package com.embc.aiblockchain.service.inventory.impl;

import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.model.User;
import com.embc.aiblockchain.model.inventory.InventoryItem;
import com.embc.aiblockchain.model.inventory.InventoryTransaction;
import com.embc.aiblockchain.repository.UserRepository;
import com.embc.aiblockchain.repository.inventory.InventoryItemRepository;
import com.embc.aiblockchain.repository.inventory.InventoryTransactionRepository;
import com.embc.aiblockchain.service.inventory.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {
    
    private final InventoryItemRepository itemRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final UserRepository userRepository;
    
    @Override
    @Transactional
    public InventoryItem createItem(InventoryItem item, Long createdBy) {
        // Validate SKU uniqueness
        if (itemRepository.findBySku(item.getSku()).isPresent()) {
            throw new IllegalArgumentException("SKU already exists: " + item.getSku());
        }
        
        // Set default values
        item.setCurrentQuantity(item.getCurrentQuantity() != null ? item.getCurrentQuantity() : 0);
        item.setIsActive(true);
        
        // Save the item
        InventoryItem savedItem = itemRepository.save(item);
        log.info("Created inventory item: {} by user {}", savedItem.getId(), createdBy);
        
        return savedItem;
    }
    
    @Override
    @Transactional
    public InventoryItem updateItem(Long id, InventoryItem item, Long updatedBy) {
        InventoryItem existingItem = itemRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Inventory item not found with id: " + id));
        
        // Update fields
        existingItem.setName(item.getName());
        existingItem.setDescription(item.getDescription());
        existingItem.setCategory(item.getCategory());
        existingItem.setUnitOfMeasure(item.getUnitOfMeasure());
        existingItem.setUnitPrice(item.getUnitPrice());
        existingItem.setMinimumQuantity(item.getMinimumQuantity());
        existingItem.setReorderLevel(item.getReorderLevel());
        existingItem.setLocation(item.getLocation());
        existingItem.setIsActive(item.getIsActive());
        
        // Save the updated item
        InventoryItem updatedItem = itemRepository.save(existingItem);
        log.info("Updated inventory item: {} by user {}", id, updatedBy);
        
        return updatedItem;
    }
    
    @Override
    @Transactional
    public void deleteItem(Long id) {
        // Instead of deleting, we'll deactivate the item
        InventoryItem item = itemRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Inventory item not found with id: " + id));
        
        if (item.getCurrentQuantity() > 0) {
            throw new IllegalStateException("Cannot deactivate item with remaining stock");
        }
        
        item.setIsActive(false);
        itemRepository.save(item);
        log.info("Deactivated inventory item: {}", id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public InventoryItem getItemById(Long id) {
        return itemRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Inventory item not found with id: " + id));
    }
    
    @Override
    @Transactional(readOnly = true)
    public InventoryItem getItemBySku(String sku) {
        return itemRepository.findBySku(sku)
            .orElseThrow(() -> new ResourceNotFoundException("Inventory item not found with SKU: " + sku));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<InventoryItem> searchItems(String searchTerm, String category, Boolean isActive, Pageable pageable) {
        return itemRepository.search(searchTerm, category, isActive, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<InventoryItem> getLowStockItems() {
        return itemRepository.findItemsBelowReorderLevel();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<InventoryItem> getOutOfStockItems() {
        return itemRepository.findOutOfStockItems();
    }
    
    @Override
    @Transactional
    public InventoryTransaction recordTransaction(InventoryTransaction transaction, Long performedBy) {
        // Validate item exists and is active
        InventoryItem item = itemRepository.findById(transaction.getItem().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Inventory item not found with id: " + transaction.getItem().getId()));
        
        if (!item.getIsActive()) {
            throw new IllegalStateException("Cannot record transaction for inactive item");
        }
        
        // Set performed by user
        User user = userRepository.findById(performedBy)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + performedBy));
        transaction.setPerformedBy(user);
        
        // Set transaction date if not set
        if (transaction.getTransactionDate() == null) {
            transaction.setTransactionDate(LocalDateTime.now());
        }
        
        // Calculate total value if not set
        if (transaction.getUnitPrice() != null && transaction.getQuantity() != null) {
            transaction.setTotalValue(transaction.getUnitPrice().multiply(BigDecimal.valueOf(transaction.getQuantity())));
        }
        
        // Update inventory levels
        int newQuantity = item.getCurrentQuantity();
        switch (transaction.getTransactionType()) {
            case PURCHASE:
            case RETURN:
            case PRODUCTION_IN:
            case TRANSFER_IN:
                newQuantity += transaction.getQuantity();
                break;
            case SALE:
            case LOSS:
            case PRODUCTION_OUT:
            case TRANSFER_OUT:
                if (item.getCurrentQuantity() < transaction.getQuantity()) {
                    throw new IllegalStateException("Insufficient stock for item: " + item.getSku());
                }
                newQuantity -= transaction.getQuantity();
                break;
            case ADJUSTMENT:
                newQuantity = transaction.getQuantity();
                break;
        }
        
        // Save transaction
        InventoryTransaction savedTransaction = transactionRepository.save(transaction);
        
        // Update item quantity
        item.setCurrentQuantity(newQuantity);
        itemRepository.save(item);
        
        log.info("Recorded {} transaction for item {}: {} units. New quantity: {}", 
                transaction.getTransactionType(), item.getSku(), transaction.getQuantity(), newQuantity);
        
        return savedTransaction;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<InventoryTransaction> getItemTransactions(Long itemId, LocalDateTime startDate, 
                                                         LocalDateTime endDate, 
                                                         InventoryTransaction.TransactionType type, 
                                                         Pageable pageable) {
        return transactionRepository.findItemTransactions(itemId, startDate, endDate, type, pageable);
    }
    
    @Override
    @Transactional
    public void adjustInventory(Long itemId, int quantity, String reason, String reference, Long performedBy) {
        InventoryItem item = itemRepository.findById(itemId)
            .orElseThrow(() -> new ResourceNotFoundException("Inventory item not found with id: " + itemId));
        
        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setItem(item);
        transaction.setTransactionType(InventoryTransaction.TransactionType.ADJUSTMENT);
        transaction.setQuantity(quantity);
        transaction.setReferenceNumber(reference);
        transaction.setNotes(reason);
        
        recordTransaction(transaction, performedBy);
    }
    
    @Override
    @Transactional
    public void transferInventory(Long fromItemId, Long toItemId, int quantity, String reference, Long performedBy) {
        if (fromItemId.equals(toItemId)) {
            throw new IllegalArgumentException("Source and destination items cannot be the same");
        }
        
        // First record the outbound transaction
        InventoryTransaction outbound = new InventoryTransaction();
        outbound.setItem(new InventoryItem());
        outbound.getItem().setId(fromItemId);
        outbound.setTransactionType(InventoryTransaction.TransactionType.TRANSFER_OUT);
        outbound.setQuantity(quantity);
        outbound.setReferenceNumber(reference);
        outbound.setNotes("Transfer to item ID: " + toItemId);
        recordTransaction(outbound, performedBy);
        
        // Then record the inbound transaction
        InventoryTransaction inbound = new InventoryTransaction();
        inbound.setItem(new InventoryItem());
        inbound.getItem().setId(toItemId);
        inbound.setTransactionType(InventoryTransaction.TransactionType.TRANSFER_IN);
        inbound.setQuantity(quantity);
        inbound.setReferenceNumber(reference);
        inbound.setNotes("Transfer from item ID: " + fromItemId);
        recordTransaction(inbound, performedBy);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getInventorySummary() {
        Map<String, Object> summary = new HashMap<>();
        
        // Get total items
        long totalItems = itemRepository.countByIsActive(true);
        summary.put("totalItems", totalItems);
        
        // Get out of stock items
        List<InventoryItem> outOfStock = getOutOfStockItems();
        summary.put("outOfStockCount", outOfStock.size());
        
        // Get low stock items
        List<InventoryItem> lowStock = getLowStockItems();
        summary.put("lowStockCount", lowStock.size());
        
        // Get inventory value
        BigDecimal totalValue = itemRepository.sumInventoryValue();
        summary.put("totalValue", totalValue != null ? totalValue : BigDecimal.ZERO);
        
        // Get summary by category
        List<Object[]> categorySummary = itemRepository.getInventorySummaryByCategory();
        List<Map<String, Object>> categoryData = categorySummary.stream()
            .map(row -> {
                Map<String, Object> data = new HashMap<>();
                data.put("category", row[0]);
                data.put("count", row[1]);
                data.put("value", row[2]);
                return data;
            })
            .collect(Collectors.toList());
        summary.put("byCategory", categoryData);
        
        return summary;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getCategorySummary(String category, LocalDateTime startDate, LocalDateTime endDate) {
        Map<String, Object> summary = new HashMap<>();
        
        // Get all items in category
        List<InventoryItem> items = itemRepository.findByCategory(category);
        summary.put("itemCount", items.size());
        
        // Get movement report
        List<Object[]> movementReport = transactionRepository.getCategoryMovementReport(category, startDate, endDate);
        
        // Process movement report
        List<Map<String, Object>> movementData = movementReport.stream()
            .map(row -> {
                Map<String, Object> data = new HashMap<>();
                InventoryItem item = (InventoryItem) row[0];
                data.put("itemId", item.getId());
                data.put("sku", item.getSku());
                data.put("name", item.getName());
                data.put("totalIn", row[1]);
                data.put("totalOut", row[2]);
                return data;
            })
            .collect(Collectors.toList());
        summary.put("movementReport", movementData);
        
        return summary;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getInventoryValuation() {
        return itemRepository.findActiveItems().stream()
            .map(item -> {
                Map<String, Object> data = new HashMap<>();
                data.put("id", item.getId());
                data.put("sku", item.getSku());
                data.put("name", item.getName());
                data.put("category", item.getCategory());
                data.put("quantity", item.getCurrentQuantity());
                data.put("unitPrice", item.getUnitPrice());
                data.put("totalValue", item.getUnitPrice().multiply(BigDecimal.valueOf(item.getCurrentQuantity())));
                return data;
            })
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public int getCurrentStockLevel(Long itemId) {
        return itemRepository.findById(itemId)
            .map(InventoryItem::getCurrentQuantity)
            .orElse(0);
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getInventoryValue() {
        BigDecimal value = itemRepository.sumInventoryValue();
        return value != null ? value : BigDecimal.ZERO;
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getCategoryValue(String category) {
        BigDecimal value = itemRepository.sumInventoryValueByCategory(category);
        return value != null ? value : BigDecimal.ZERO;
    }
}
