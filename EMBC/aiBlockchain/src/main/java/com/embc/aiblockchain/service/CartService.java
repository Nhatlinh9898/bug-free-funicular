package com.embc.aiblockchain.service;

import com.embc.aiblockchain.dto.CartDTO;
import com.embc.aiblockchain.dto.CartItemDTO;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.model.*;
import com.embc.aiblockchain.repository.CartItemRepository;
import com.embc.aiblockchain.repository.CartRepository;
import com.embc.aiblockchain.repository.ProductRepository;
import com.embc.aiblockchain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final ProductService productService;

    /**
     * Get or create a cart for the user
     */
    @Transactional
    public CartDTO getOrCreateCart(Long userId) {
        return cartRepository.findByUserIdWithItemsAndProducts(userId)
            .map(this::convertToDTO)
            .orElseGet(() -> createNewCart(userId));
    }

    /**
     * Add an item to the cart
     */
    @Transactional
    public CartDTO addToCart(Long userId, CartItemDTO cartItemDTO) {
        // Get or create cart
        Cart cart = cartRepository.findByUserIdWithItemsAndProducts(userId)
            .orElseGet(() -> createNewCartEntity(userId));
        
        // Validate product
        Product product = productRepository.findById(cartItemDTO.getProductId())
            .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + cartItemDTO.getProductId()));
        
        if (!product.isActive() || product.getStockQuantity() <= 0) {
            throw new IllegalStateException("Product is not available for purchase");
        }
        
        // Check if product already exists in cart
        Optional<CartItem> existingItem = cart.getItems().stream()
            .filter(item -> item.getProduct().getId().equals(product.getId()))
            .findFirst();
        
        if (existingItem.isPresent()) {
            // Update quantity if item already exists
            CartItem item = existingItem.get();
            int newQuantity = item.getQuantity() + cartItemDTO.getQuantity();
            
            // Validate max order quantity
            if (product.getMaxOrderQuantity() != null && newQuantity > product.getMaxOrderQuantity()) {
                throw new IllegalStateException("Maximum order quantity for this product is " + product.getMaxOrderQuantity());
            }
            
            item.setQuantity(newQuantity);
            cartItemRepository.save(item);
        } else {
            // Add new item to cart
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(cartItemDTO.getQuantity());
            newItem.setUnitPrice(product.getPrice());
            
            // Apply discount if available
            if (product.getDiscount() != null && product.getDiscount() > 0) {
                BigDecimal discountAmount = product.getPrice()
                    .multiply(BigDecimal.valueOf(product.getDiscount()))
                    .divide(BigDecimal.valueOf(100));
                newItem.setUnitPrice(product.getPrice().subtract(discountAmount));
            }
            
            cart.getItems().add(newItem);
            cartItemRepository.save(newItem);
        }
        
        // Save and return updated cart
        cart = cartRepository.save(cart);
        return convertToDTO(cart);
    }

    /**
     * Update cart item quantity
     */
    @Transactional
    public CartDTO updateCartItem(Long userId, Long itemId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user: " + userId));
        
        CartItem item = cartItemRepository.findByIdAndCartId(itemId, cart.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + itemId));
        
        // Check product availability
        Product product = item.getProduct();
        if (quantity > product.getStockQuantity()) {
            throw new IllegalStateException("Insufficient stock. Only " + product.getStockQuantity() + " items available");
        }
        
        // Validate max order quantity
        if (product.getMaxOrderQuantity() != null && quantity > product.getMaxOrderQuantity()) {
            throw new IllegalStateException("Maximum order quantity for this product is " + product.getMaxOrderQuantity());
        }
        
        item.setQuantity(quantity);
        cartItemRepository.save(item);
        
        // Refresh cart to get updated totals
        cart = cartRepository.findByUserIdWithItemsAndProducts(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
        
        return convertToDTO(cart);
    }

    /**
     * Remove an item from the cart
     */
    @Transactional
    public CartDTO removeCartItem(Long userId, Long itemId) {
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user: " + userId));
        
        CartItem item = cartItemRepository.findByIdAndCartId(itemId, cart.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + itemId));
        
        cart.getItems().remove(item);
        cartItemRepository.delete(item);
        
        // Refresh cart to get updated totals
        cart = cartRepository.findByUserIdWithItemsAndProducts(userId)
            .orElseGet(() -> createNewCartEntity(userId));
        
        return convertToDTO(cart);
    }

    /**
     * Clear the cart
     */
    @Transactional
    public void clearCart(Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user: " + userId));
        
        cart.getItems().clear();
        cartItemRepository.deleteByCartId(cart.getId());
    }

    /**
     * Get cart item count
     */
    @Transactional(readOnly = true)
    public int getCartItemCount(Long userId) {
        return cartRepository.findByUserIdWithItemsAndProducts(userId)
            .map(cart -> cart.getItems().size())
            .orElse(0);
    }

    /**
     * Merge guest cart with user cart after login
     */
    @Transactional
    public void mergeCarts(Long userId, String guestCartId) {
        // Implementation for merging guest cart with user cart
        // This would be called after a guest user logs in
    }

    // Helper methods
    private CartDTO createNewCart(Long userId) {
        Cart cart = createNewCartEntity(userId);
        return convertToDTO(cart);
    }
    
    private Cart createNewCartEntity(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        Cart cart = new Cart();
        cart.setUser(user);
        return cartRepository.save(cart);
    }
    
    private CartDTO convertToDTO(Cart cart) {
        CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);
        cartDTO.setUserId(cart.getUser().getId());
        
        // Calculate totals
        cartDTO.recalculateTotals();
        
        return cartDTO;
    }
    
    private String generateCartToken() {
        return "CART_" + UUID.randomUUID().toString().replace("-", "").toUpperCase();
    }
}
