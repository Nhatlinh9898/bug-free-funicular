package com.embc.aiblockchain.dto.inventory;

import com.embc.aiblockchain.model.inventory.InventoryTransaction;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class InventoryTransactionRequest {
    
    @Schema(description = "ID of the inventory item", example = "1")
    @NotNull(message = "Item ID is required")
    private Long itemId;
    
    @Schema(description = "Type of transaction", example = "PURCHASE")
    @NotNull(message = "Transaction type is required")
    private InventoryTransaction.TransactionType transactionType;
    
    @Schema(description = "Quantity of items", example = "100")
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be positive")
    private Integer quantity;
    
    @Schema(description = "Unit price", example = "100.00")
    @DecimalMin(value = "0.00", message = "Unit price must be non-negative")
    private BigDecimal unitPrice;
    
    @Schema(description = "Total value", example = "10000.00")
    @DecimalMin(value = "0.00", message = "Total value must be non-negative")
    private BigDecimal totalValue;
    
    @Schema(description = "Reference number", example = "PO123")
    @Size(max = 50, message = "Reference number must be less than 50 characters")
    private String referenceNumber;
    
    @Schema(description = "Transaction date", example = "2025-06-06T17:17:58")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime transactionDate;
    
    @Schema(description = "Notes", example = "Purchase from supplier")
    @Size(max = 500, message = "Notes must be less than 500 characters")
    private String notes;
}
