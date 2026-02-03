package com.embc.aiblockchain.controller;

import com.embc.aiblockchain.dto.CartDTO;
import com.embc.aiblockchain.dto.CartItemDTO;
import com.embc.aiblockchain.service.CartService;
import io.swagger.annotations.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@Api(tags = "Cart Management", description = "APIs for managing shopping cart")
public class CartController {

    private final CartService cartService;

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    @ApiOperation(value = "Get user's shopping cart", response = CartDTO.class)
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Successfully retrieved cart"),
        @ApiResponse(code = 401, message = "Not authenticated"),
        @ApiResponse(code = 403, message = "Not authorized")
    })
    public ResponseEntity<CartDTO> getCart() {
        // In a real app, you'd get the current user ID from the security context
        Long userId = getCurrentUserId();
        CartDTO cart = cartService.getOrCreateCart(userId);
        return ResponseEntity.ok(cart);
    }

    @PostMapping("/items")
    @PreAuthorize("hasRole('USER')")
    @ApiOperation(value = "Add item to cart", response = CartDTO.class)
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Item added to cart"),
        @ApiResponse(code = 400, message = "Invalid input"),
        @ApiResponse(code = 401, message = "Not authenticated"),
        @ApiResponse(code = 403, message = "Not authorized"),
        @ApiResponse(code = 404, message = "Product not found")
    })
    public ResponseEntity<CartDTO> addToCart(
            @ApiParam(value = "Cart item details", required = true)
            @Valid @RequestBody CartItemDTO cartItemDTO) {
        
        Long userId = getCurrentUserId();
        CartDTO cart = cartService.addToCart(userId, cartItemDTO);
        return ResponseEntity.ok(cart);
    }

    @PutMapping("/items/{itemId}")
    @PreAuthorize("hasRole('USER')")
    @ApiOperation(value = "Update cart item quantity", response = CartDTO.class)
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Cart item updated"),
        @ApiResponse(code = 400, message = "Invalid input"),
        @ApiResponse(code = 401, message = "Not authenticated"),
        @ApiResponse(code = 403, message = "Not authorized"),
        @ApiResponse(code = 404, message = "Cart or item not found")
    })
    public ResponseEntity<CartDTO> updateCartItem(
            @ApiParam(value = "ID of the cart item to update", required = true)
            @PathVariable Long itemId,
            @ApiParam(value = "New quantity for the item", required = true, example = "2")
            @RequestParam int quantity) {
        
        Long userId = getCurrentUserId();
        CartDTO cart = cartService.updateCartItem(userId, itemId, quantity);
        return ResponseEntity.ok(cart);
    }

    @DeleteMapping("/items/{itemId}")
    @PreAuthorize("hasRole('USER')")
    @ApiOperation(value = "Remove item from cart", response = CartDTO.class)
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Item removed from cart"),
        @ApiResponse(code = 401, message = "Not authenticated"),
        @ApiResponse(code = 403, message = "Not authorized"),
        @ApiResponse(code = 404, message = "Cart or item not found")
    })
    public ResponseEntity<CartDTO> removeCartItem(
            @ApiParam(value = "ID of the cart item to remove", required = true)
            @PathVariable Long itemId) {
        
        Long userId = getCurrentUserId();
        CartDTO cart = cartService.removeCartItem(userId, itemId);
        return ResponseEntity.ok(cart);
    }

    @DeleteMapping
    @PreAuthorize("hasRole('USER')")
    @ApiOperation(value = "Clear the cart")
    @ApiResponses(value = {
        @ApiResponse(code = 204, message = "Cart cleared"),
        @ApiResponse(code = 401, message = "Not authenticated"),
        @ApiResponse(code = 403, message = "Not authorized")
    })
    public ResponseEntity<Void> clearCart() {
        Long userId = getCurrentUserId();
        cartService.clearCart(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    @PreAuthorize("hasRole('USER')")
    @ApiOperation(value = "Get cart item count", response = Integer.class)
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Successfully retrieved item count"),
        @ApiResponse(code = 401, message = "Not authenticated"),
        @ApiResponse(code = 403, message = "Not authorized")
    })
    public ResponseEntity<Integer> getCartItemCount() {
        Long userId = getCurrentUserId();
        int count = cartService.getCartItemCount(userId);
        return ResponseEntity.ok(count);
    }
    
    // Helper method to get current user ID (to be implemented with Spring Security)
    private Long getCurrentUserId() {
        // In a real app, you'd get this from the security context
        // For example: 
        // Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        // return ((UserPrincipal) authentication.getPrincipal()).getId();
        return 1L; // Placeholder - replace with actual implementation
    }
}
