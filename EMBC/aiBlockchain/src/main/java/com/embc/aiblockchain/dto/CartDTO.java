package com.embc.aiblockchain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@ApiModel(description = "Data Transfer Object for Shopping Cart")
public class CartDTO {
    
    @ApiModelProperty(notes = "Cart ID (auto-generated)")
    private Long id;
    
    @ApiModelProperty(notes = "User ID who owns this cart")
    private Long userId;
    
    @ApiModelProperty(notes = "List of items in the cart")
    private List<CartItemDTO> items = new ArrayList<>();
    
    @ApiModelProperty(notes = "Total number of items in the cart")
    private int totalItems = 0;
    
    @ApiModelProperty(notes = "Subtotal of all items before discounts and taxes")
    private BigDecimal subtotal = BigDecimal.ZERO;
    
    @ApiModelProperty(notes = "Total discount amount")
    private BigDecimal discount = BigDecimal.ZERO;
    
    @ApiModelProperty(notes = "Tax amount")
    private BigDecimal tax = BigDecimal.ZERO;
    
    @ApiModelProperty(notes = "Shipping cost")
    private BigDecimal shipping = BigDecimal.ZERO;
    
    @ApiModelProperty(notes = "Grand total amount to be paid")
    private BigDecimal total = BigDecimal.ZERO;
    
    @ApiModelProperty(notes = "Date when the cart was created")
    private LocalDateTime createdAt;
    
    @ApiModelProperty(notes = "Date when the cart was last updated")
    private LocalDateTime updatedAt;
    
    // Helper methods
    public void addItem(CartItemDTO item) {
        items.add(item);
        recalculateTotals();
    }
    
    public void removeItem(CartItemDTO item) {
        items.remove(item);
        recalculateTotals();
    }
    
    public void clear() {
        items.clear();
        recalculateTotals();
    }
    
    public void recalculateTotals() {
        // Calculate subtotal
        this.subtotal = items.stream()
            .map(CartItemDTO::calculateTotalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Calculate total items
        this.totalItems = items.stream()
            .mapToInt(CartItemDTO::getQuantity)
            .sum();
        
        // Calculate total (subtotal - discount + tax + shipping)
        this.total = subtotal
            .subtract(discount)
            .add(tax)
            .add(shipping)
            .max(BigDecimal.ZERO); // Ensure total is not negative
    }
    
    public boolean isEmpty() {
        return items.isEmpty();
    }
    
    public boolean containsProduct(Long productId) {
        return items.stream()
            .anyMatch(item -> item.getProductId().equals(productId));
    }
}
