package com.embc.aiblockchain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
@ApiModel(description = "Data Transfer Object for Cart Item")
public class CartItemDTO {
    
    @ApiModelProperty(notes = "Cart Item ID (auto-generated)")
    private Long id;
    
    @NotNull(message = "Product ID is required")
    @ApiModelProperty(notes = "ID of the product", required = true)
    private Long productId;
    
    @NotNull(message = "Product name is required")
    @ApiModelProperty(notes = "Name of the product", required = true)
    private String productName;
    
    @Min(value = 1, message = "Quantity must be at least 1")
    @ApiModelProperty(notes = "Quantity of the product in the cart", required = true, example = "1")
    private int quantity;
    
    @ApiModelProperty(notes = "Unit price of the product")
    private BigDecimal unitPrice;
    
    @ApiModelProperty(notes = "Total price for this item (quantity * unitPrice)")
    private BigDecimal totalPrice;
    
    @ApiModelProperty(notes = "URL to the product image")
    private String imageUrl;
    
    @ApiModelProperty(notes = "Whether the product is still available")
    private boolean available = true;
    
    @ApiModelProperty(notes = "Available stock quantity")
    private Integer availableStock;
    
    // Calculate total price
    public BigDecimal calculateTotalPrice() {
        if (unitPrice != null && quantity > 0) {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
        return BigDecimal.ZERO;
    }
}
