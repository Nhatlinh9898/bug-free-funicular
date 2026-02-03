package com.embc.aiblockchain.controller.inventory;

import com.embc.aiblockchain.dto.inventory.InventoryItemRequest;
import com.embc.aiblockchain.dto.inventory.InventoryTransactionRequest;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.model.inventory.InventoryItem;
import com.embc.aiblockchain.model.inventory.InventoryTransaction;
import com.embc.aiblockchain.security.CurrentUser;
import com.embc.aiblockchain.security.UserPrincipal;
import com.embc.aiblockchain.service.inventory.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Tag(name = "Inventory Management", description = "APIs for managing inventory items and transactions")
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Validated
public class InventoryController {
    
    private final InventoryService inventoryService;
    
    @Operation(summary = "Create a new inventory item")
    @PostMapping("/items")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<InventoryItem> createItem(
        @RequestBody @Validated InventoryItemRequest request,
        @CurrentUser UserPrincipal currentUser
    ) {
        return ResponseEntity.ok(inventoryService.createItem(convertToItem(request), currentUser.getId()));
    }
    
    @Operation(summary = "Update an existing inventory item")
    @PutMapping("/items/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<InventoryItem> updateItem(
        @PathVariable Long id,
        @RequestBody @Validated InventoryItemRequest request,
        @CurrentUser UserPrincipal currentUser
    ) {
        return ResponseEntity.ok(inventoryService.updateItem(id, convertToItem(request), currentUser.getId()));
    }
    
    @Operation(summary = "Delete an inventory item")
    @DeleteMapping("/items/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<Void> deleteItem(
        @PathVariable Long id
    ) {
        inventoryService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }
    
    @Operation(summary = "Get an inventory item by ID")
    @GetMapping("/items/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<InventoryItem> getItemById(
        @PathVariable Long id
    ) {
        return ResponseEntity.ok(inventoryService.getItemById(id));
    }
    
    @Operation(summary = "Get an inventory item by SKU")
    @GetMapping("/items/sku/{sku}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<InventoryItem> getItemBySku(
        @PathVariable String sku
    ) {
        return ResponseEntity.ok(inventoryService.getItemBySku(sku));
    }
    
    @Operation(summary = "Search inventory items")
    @GetMapping("/items")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Page<InventoryItem>> searchItems(
        @RequestParam(required = false) String searchTerm,
        @RequestParam(required = false) String category,
        @RequestParam(required = false) Boolean isActive,
        @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(inventoryService.searchItems(searchTerm, category, isActive, pageable));
    }
    
    @Operation(summary = "Get items below reorder level")
    @GetMapping("/items/low-stock")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<InventoryItem>> getLowStockItems() {
        return ResponseEntity.ok(inventoryService.getLowStockItems());
    }
    
    @Operation(summary = "Get out of stock items")
    @GetMapping("/items/out-of-stock")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<InventoryItem>> getOutOfStockItems() {
        return ResponseEntity.ok(inventoryService.getOutOfStockItems());
    }
    
    @Operation(summary = "Record an inventory transaction")
    @PostMapping("/transactions")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<InventoryTransaction> recordTransaction(
        @RequestBody @Validated InventoryTransactionRequest request,
        @CurrentUser UserPrincipal currentUser
    ) {
        return ResponseEntity.ok(inventoryService.recordTransaction(convertToTransaction(request), currentUser.getId()));
    }
    
    @Operation(summary = "Get item transactions")
    @GetMapping("/items/{id}/transactions")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Page<InventoryTransaction>> getItemTransactions(
        @PathVariable Long id,
        @RequestParam(required = false) LocalDateTime startDate,
        @RequestParam(required = false) LocalDateTime endDate,
        @RequestParam(required = false) InventoryTransaction.TransactionType type,
        @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(inventoryService.getItemTransactions(id, startDate, endDate, type, pageable));
    }
    
    @Operation(summary = "Adjust inventory quantity")
    @PostMapping("/items/{id}/adjust")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<Void> adjustInventory(
        @PathVariable Long id,
        @RequestParam int quantity,
        @RequestParam String reason,
        @RequestParam(required = false) String reference,
        @CurrentUser UserPrincipal currentUser
    ) {
        inventoryService.adjustInventory(id, quantity, reason, reference, currentUser.getId());
        return ResponseEntity.noContent().build();
    }
    
    @Operation(summary = "Transfer inventory between items")
    @PostMapping("/items/transfer")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<Void> transferInventory(
        @RequestParam Long fromItemId,
        @RequestParam Long toItemId,
        @RequestParam int quantity,
        @RequestParam(required = false) String reference,
        @CurrentUser UserPrincipal currentUser
    ) {
        inventoryService.transferInventory(fromItemId, toItemId, quantity, reference, currentUser.getId());
        return ResponseEntity.noContent().build();
    }
    
    @Operation(summary = "Get inventory summary")
    @GetMapping("/summary")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, Object>> getInventorySummary() {
        return ResponseEntity.ok(inventoryService.getInventorySummary());
    }
    
    @Operation(summary = "Get inventory category summary")
    @GetMapping("/summary/category/{category}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, Object>> getCategorySummary(
        @PathVariable String category,
        @RequestParam(required = false) LocalDateTime startDate,
        @RequestParam(required = false) LocalDateTime endDate
    ) {
        return ResponseEntity.ok(inventoryService.getCategorySummary(category, startDate, endDate));
    }
    
    @Operation(summary = "Get inventory valuation")
    @GetMapping("/valuation")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Map<String, Object>>> getInventoryValuation() {
        return ResponseEntity.ok(inventoryService.getInventoryValuation());
    }
    
    @Operation(summary = "Get current stock level for an item")
    @GetMapping("/items/{id}/stock-level")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Integer> getCurrentStockLevel(
        @PathVariable Long id
    ) {
        return ResponseEntity.ok(inventoryService.getCurrentStockLevel(id));
    }
    
    @Operation(summary = "Get total inventory value")
    @GetMapping("/value")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BigDecimal> getInventoryValue() {
        return ResponseEntity.ok(inventoryService.getInventoryValue());
    }
    
    @Operation(summary = "Get category value")
    @GetMapping("/value/category/{category}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BigDecimal> getCategoryValue(
        @PathVariable String category
    ) {
        return ResponseEntity.ok(inventoryService.getCategoryValue(category));
    }

    private InventoryItem convertToItem(InventoryItemRequest request) {
        InventoryItem item = new InventoryItem();
        item.setSku(request.getSku());
        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setCategory(request.getCategory());
        item.setUnitOfMeasure(request.getUnitOfMeasure());
        item.setUnitPrice(request.getUnitPrice());
        item.setCurrentQuantity(request.getCurrentQuantity());
        item.setMinimumQuantity(request.getMinimumQuantity());
        item.setReorderLevel(request.getReorderLevel());
        item.setLocation(request.getLocation());
        item.setIsActive(request.getIsActive());
        return item;
    }

    private InventoryTransaction convertToTransaction(InventoryTransactionRequest request) {
        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setItem(new InventoryItem());
        transaction.getItem().setId(request.getItemId());
        transaction.setTransactionType(request.getTransactionType());
        transaction.setQuantity(request.getQuantity());
        transaction.setUnitPrice(request.getUnitPrice());
        transaction.setTotalValue(request.getTotalValue());
        transaction.setReferenceNumber(request.getReferenceNumber());
        transaction.setTransactionDate(request.getTransactionDate());
        transaction.setNotes(request.getNotes());
        return transaction;
    }
}
