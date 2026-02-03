package com.embc.aiblockchain.util;

import com.embc.aiblockchain.dto.CartDTO;
import com.embc.aiblockchain.dto.CartItemDTO;
import com.embc.aiblockchain.model.Cart;
import com.embc.aiblockchain.model.CartItem;
import com.embc.aiblockchain.model.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class CartUtils {

    private CartUtils() {
        // Private constructor to prevent instantiation
    }
    
    /**
     * Calculate cart subtotal (sum of all item prices)
     */
    public static BigDecimal calculateSubtotal(List<CartItem> items) {
        return items.stream()
            .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * Calculate cart total (subtotal + tax + shipping - discount)
     */
    public static BigDecimal calculateTotal(Cart cart) {
        BigDecimal subtotal = calculateSubtotal(cart.getItems());
        // In a real app, you would add tax, shipping, and subtract discounts here
        return subtotal;
    }
    
    /**
     * Check if a product can be added to the cart based on stock and max order quantity
     */
    public static boolean canAddToCart(Product product, int quantity) {
        if (!product.isActive() || product.getStockQuantity() <= 0) {
            return false;
        }
        
        if (product.getMaxOrderQuantity() != null && quantity > product.getMaxOrderQuantity()) {
            return false;
        }
        
        return quantity <= product.getStockQuantity();
    }
    
    /**
     * Validate cart items (check stock, active status, etc.)
     */
    public static void validateCartItems(Cart cart) {
        for (CartItem item : cart.getItems()) {
            Product product = item.getProduct();
            if (!product.isActive()) {
                throw new IllegalStateException("Product " + product.getName() + " is no longer available");
            }
            
            if (product.getStockQuantity() < item.getQuantity()) {
                throw new IllegalStateException("Insufficient stock for product: " + product.getName() + 
                    ". Available: " + product.getStockQuantity() + 
                    ", Requested: " + item.getQuantity());
            }
            
            if (product.getMaxOrderQuantity() != null && item.getQuantity() > product.getMaxOrderQuantity()) {
                throw new IllegalStateException("Maximum order quantity for " + product.getName() + 
                    " is " + product.getMaxOrderQuantity());
            }
        }
    }
    
    /**
     * Convert Cart entity to DTO
     */
    public static CartDTO convertToDTO(Cart cart) {
        CartDTO dto = new CartDTO();
        dto.setId(cart.getId());
        dto.setUserId(cart.getUser().getId());
        
        // Convert cart items to DTOs
        List<CartItemDTO> itemDTOs = cart.getItems().stream()
            .map(CartUtils::convertToItemDTO)
            .collect(Collectors.toList());
        
        dto.setItems(itemDTOs);
        dto.recalculateTotals();
        
        return dto;
    }
    
    /**
     * Convert CartItem entity to DTO
     */
    public static CartItemDTO convertToItemDTO(CartItem item) {
        CartItemDTO dto = new CartItemDTO();
        dto.setId(item.getId());
        dto.setProductId(item.getProduct().getId());
        dto.setProductName(item.getProduct().getName());
        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setTotalPrice(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        dto.setImageUrl(item.getProduct().getImageUrl());
        dto.setAvailable(true);
        dto.setAvailableStock(item.getProduct().getStockQuantity());
        
        return dto;
    }
    
    /**
     * Get the total number of items in the cart
     */
    public static int getItemCount(Cart cart) {
        if (cart == null || cart.getItems() == null) {
            return 0;
        }
        return cart.getItems().stream()
            .mapToInt(CartItem::getQuantity)
            .sum();
    }
    
    /**
     * Check if the cart is empty
     */
    public static boolean isEmpty(Cart cart) {
        return cart == null || cart.getItems() == null || cart.getItems().isEmpty();
    }
}
