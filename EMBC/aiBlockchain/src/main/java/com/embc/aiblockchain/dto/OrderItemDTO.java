package com.embc.aiblockchain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
@ApiModel(description = "Data Transfer Object for Order Item")
public class OrderItemDTO {
    
    @ApiModelProperty(notes = "Order Item ID (auto-generated)")
    private Long id;
    
    @NotNull(message = "Product ID is required")
    @ApiModelProperty(notes = "ID of the product", required = true)
    private Long productId;
    
    @ApiModelProperty(notes = "Name of the product")
    private String productName;
    
    @ApiModelProperty(notes = "Description of the product")
    private String productDescription;
    
    @ApiModelProperty(notes = "SKU of the product")
    private String productSku;
    
    @ApiModelProperty(notes = "URL to the product image")
    private String productImageUrl;
    
    @Min(value = 1, message = "Quantity must be at least 1")
    @ApiModelProperty(notes = "Quantity of the product in the order", required = true, example = "1")
    private int quantity;
    
    @ApiModelProperty(notes = "Unit price of the product at the time of purchase")
    private BigDecimal unitPrice;
    
    @ApiModelProperty(notes = "Discount amount for this item")
    private BigDecimal discountAmount = BigDecimal.ZERO;
    
    @ApiModelProperty(notes = "Tax amount for this item")
    private BigDecimal taxAmount = BigDecimal.ZERO;
    
    @ApiModelProperty(notes = "Total price for this item (quantity * unitPrice - discount + tax)")
    private BigDecimal totalPrice;
    
    @ApiModelProperty(notes = "Additional notes for this order item")
    private String notes;
    
    // Calculate total price for this order item
    public BigDecimal calculateTotalPrice() {
        if (unitPrice == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal basePrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
        return basePrice
            .subtract(discountAmount != null ? discountAmount : BigDecimal.ZERO)
            .add(taxAmount != null ? taxAmount : BigDecimal.ZERO);
    }
}
