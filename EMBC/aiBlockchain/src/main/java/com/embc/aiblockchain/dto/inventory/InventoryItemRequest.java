package com.embc.aiblockchain.dto.inventory;

import com.embc.aiblockchain.validator.inventory.ValidInventoryItem;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import javax.validation.constraints.*;
import java.math.BigDecimal;

@Data
@ValidInventoryItem
public class InventoryItemRequest {
    
    @Schema(description = "Unique Stock Keeping Unit", example = "SKU123")
    @NotBlank(message = "SKU is required")
    @Size(max = 50, message = "SKU must be less than 50 characters")
    private String sku;
    
    @Schema(description = "Item name", example = "Product A")
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be less than 100 characters")
    private String name;
    
    @Schema(description = "Item description", example = "Description of product")
    @Size(max = 500, message = "Description must be less than 500 characters")
    private String description;
    
    @Schema(description = "Item category", example = "Electronics")
    @NotBlank(message = "Category is required")
    @Size(max = 50, message = "Category must be less than 50 characters")
    private String category;
    
    @Schema(description = "Unit of measure", example = "PCS")
    @NotBlank(message = "Unit of measure is required")
    @Size(max = 20, message = "Unit of measure must be less than 20 characters")
    private String unitOfMeasure;
    
    @Schema(description = "Unit price", example = "100.00")
    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.00", message = "Unit price must be non-negative")
    private BigDecimal unitPrice;
    
    @Schema(description = "Current quantity", example = "100")
    @NotNull(message = "Current quantity is required")
    @Min(value = 0, message = "Quantity must be non-negative")
    private Integer currentQuantity;
    
    @Schema(description = "Minimum quantity before reorder", example = "10")
    @NotNull(message = "Minimum quantity is required")
    @Min(value = 0, message = "Minimum quantity must be non-negative")
    private Integer minimumQuantity;
    
    @Schema(description = "Reorder level", example = "20")
    @NotNull(message = "Reorder level is required")
    @Min(value = 0, message = "Reorder level must be non-negative")
    private Integer reorderLevel;
    
    @Schema(description = "Storage location", example = "Warehouse A")
    @Size(max = 100, message = "Location must be less than 100 characters")
    private String location;
    
    @Schema(description = "Active status", example = "true")
    private Boolean isActive = true;
}
