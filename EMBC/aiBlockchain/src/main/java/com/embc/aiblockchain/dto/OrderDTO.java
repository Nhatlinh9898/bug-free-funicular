package com.embc.aiblockchain.dto;

import com.embc.aiblockchain.model.Order;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@ApiModel(description = "Data Transfer Object for Order")
public class OrderDTO {
    
    @ApiModelProperty(notes = "Order ID (auto-generated)")
    private Long id;
    
    @ApiModelProperty(notes = "Unique order number", example = "ORD-123456")
    private String orderNumber;
    
    @ApiModelProperty(notes = "ID of the user who placed the order")
    private Long userId;
    
    @Valid
    @NotEmpty(message = "Order must have at least one item")
    @ApiModelProperty(notes = "List of items in the order", required = true)
    private List<OrderItemDTO> items = new ArrayList<>();
    
    @ApiModelProperty(notes = "Current status of the order", example = "PENDING")
    private String status;
    
    @ApiModelProperty(notes = "Payment status of the order", example = "PENDING")
    private String paymentStatus;
    
    @ApiModelProperty(notes = "Subtotal of all items before discounts and taxes")
    private BigDecimal subtotal = BigDecimal.ZERO;
    
    @ApiModelProperty(notes = "Total tax amount")
    private BigDecimal taxAmount = BigDecimal.ZERO;
    
    @ApiModelProperty(notes = "Shipping cost")
    private BigDecimal shippingCost = BigDecimal.ZERO;
    
    @ApiModelProperty(notes = "Total discount amount")
    private BigDecimal discountAmount = BigDecimal.ZERO;
    
    @ApiModelProperty(notes = "Grand total amount to be paid")
    private BigDecimal total = BigDecimal.ZERO;
    
    @ApiModelProperty(notes = "Payment method used for this order")
    private String paymentMethod;
    
    @ApiModelProperty(notes = "Shipping address in JSON format")
    private String shippingAddress;
    
    @ApiModelProperty(notes = "Billing address in JSON format")
    private String billingAddress;
    
    @ApiModelProperty(notes = "Customer notes or special instructions")
    private String customerNote;
    
    @ApiModelProperty(notes = "Tracking number for the shipment")
    private String trackingNumber;
    
    @ApiModelProperty(notes = "URL to track the shipment")
    private String trackingUrl;
    
    @ApiModelProperty(notes = "Shipping method used")
    private String shippingMethod;
    
    @ApiModelProperty(notes = "Date when the order was created")
    private LocalDateTime createdAt;
    
    @ApiModelProperty(notes = "Date when the order was last updated")
    private LocalDateTime updatedAt;
    
    @ApiModelProperty(notes = "Date when the order was paid")
    private LocalDateTime paidAt;
    
    @ApiModelProperty(notes = "Date when the order was shipped")
    private LocalDateTime shippedAt;
    
    @ApiModelProperty(notes = "Date when the order was delivered")
    private LocalDateTime deliveredAt;
    
    @ApiModelProperty(notes = "Date when the order was cancelled")
    private LocalDateTime cancelledAt;
    
    // Helper methods
    public void addItem(OrderItemDTO item) {
        items.add(item);
        recalculateTotals();
    }
    
    public void removeItem(OrderItemDTO item) {
        items.remove(item);
        recalculateTotals();
    }
    
    public void recalculateTotals() {
        // Calculate subtotal from items
        this.subtotal = items.stream()
            .map(OrderItemDTO::calculateTotalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Calculate total (subtotal - discount + tax + shipping)
        this.total = subtotal
            .subtract(discountAmount != null ? discountAmount : BigDecimal.ZERO)
            .add(taxAmount != null ? taxAmount : BigDecimal.ZERO)
            .add(shippingCost != null ? shippingCost : BigDecimal.ZERO)
            .max(BigDecimal.ZERO); // Ensure total is not negative
    }
    
    public boolean isPaid() {
        return Order.PaymentStatus.PAID.name().equals(paymentStatus);
    }
    
    public boolean isCompleted() {
        return Order.OrderStatus.DELIVERED.name().equals(status);
    }
    
    public boolean isCancelled() {
        return Order.OrderStatus.CANCELLED.name().equals(status);
    }
    
    public boolean canBeCancelled() {
        return Order.OrderStatus.PENDING.name().equals(status) || 
               Order.OrderStatus.PROCESSING.name().equals(status);
    }
}
