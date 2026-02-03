package com.embc.aiblockchain.controller;

import com.embc.aiblockchain.dto.OrderDTO;
import com.embc.aiblockchain.service.OrderService;
import io.swagger.annotations.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.net.URI;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Api(tags = "Order Management", description = "APIs for managing orders")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    @ApiOperation(value = "Place a new order from cart", response = OrderDTO.class)
    @ApiResponses(value = {
        @ApiResponse(code = 201, message = "Order placed successfully"),
        @ApiResponse(code = 400, message = "Invalid input"),
        @ApiResponse(code = 401, message = "Not authenticated"),
        @ApiResponse(code = 403, message = "Not authorized")
    })
    public ResponseEntity<OrderDTO> placeOrder(
            @ApiParam(value = "Order details", required = true)
            @Valid @RequestBody OrderDTO orderDTO) {
        
        Long userId = getCurrentUserId();
        OrderDTO createdOrder = orderService.placeOrder(userId, orderDTO);
        
        return ResponseEntity
            .created(URI.create("/api/orders/" + createdOrder.getId()))
            .body(createdOrder);
    }

    @GetMapping("/{orderId}")
    @PreAuthorize("hasRole('USER')")
    @ApiOperation(value = "Get order by ID", response = OrderDTO.class)
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Successfully retrieved order"),
        @ApiResponse(code = 401, message = "Not authenticated"),
        @ApiResponse(code = 403, message = "Not authorized"),
        @ApiResponse(code = 404, message = "Order not found")
    })
    public ResponseEntity<OrderDTO> getOrder(
            @ApiParam(value = "ID of the order to retrieve", required = true)
            @PathVariable Long orderId) {
        
        Long userId = getCurrentUserId();
        OrderDTO order = orderService.getOrderById(orderId, userId);
        return ResponseEntity.ok(order);
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    @ApiOperation(value = "Get user's order history", response = Page.class)
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Successfully retrieved orders"),
        @ApiResponse(code = 401, message = "Not authenticated"),
        @ApiResponse(code = 403, message = "Not authorized")
    })
    public ResponseEntity<Page<OrderDTO>> getUserOrders(
            @PageableDefault(size = 10) Pageable pageable) {
        
        Long userId = getCurrentUserId();
        Page<OrderDTO> orders = orderService.getUserOrders(userId, pageable);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    @ApiOperation(value = "Get all orders (Admin only)", response = Page.class)
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Successfully retrieved all orders"),
        @ApiResponse(code = 401, message = "Not authenticated"),
        @ApiResponse(code = 403, message = "Not authorized")
    })
    public ResponseEntity<Page<OrderDTO>> getAllOrders(
            @PageableDefault(size = 20) Pageable pageable) {
        
        Page<OrderDTO> orders = orderService.getAllOrders(pageable);
        return ResponseEntity.ok(orders);
    }

    @PutMapping("/{orderId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @ApiOperation(value = "Update order status (Admin only)", response = OrderDTO.class)
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Order status updated"),
        @ApiResponse(code = 400, message = "Invalid status transition"),
        @ApiResponse(code = 401, message = "Not authenticated"),
        @ApiResponse(code = 403, message = "Not authorized"),
        @ApiResponse(code = 404, message = "Order not found")
    })
    public ResponseEntity<OrderDTO> updateOrderStatus(
            @ApiParam(value = "ID of the order to update", required = true)
            @PathVariable Long orderId,
            @ApiParam(value = "New status for the order", required = true, example = "PROCESSING")
            @RequestParam String status) {
        
        OrderDTO updatedOrder = orderService.updateOrderStatus(orderId, status);
        return ResponseEntity.ok(updatedOrder);
    }

    @PutMapping("/{orderId}/payment-status")
    @PreAuthorize("hasRole('ADMIN')")
    @ApiOperation(value = "Update payment status (Admin only)", response = OrderDTO.class)
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Payment status updated"),
        @ApiResponse(code = 400, message = "Invalid payment status"),
        @ApiResponse(code = 401, message = "Not authenticated"),
        @ApiResponse(code = 403, message = "Not authorized"),
        @ApiResponse(code = 404, message = "Order not found")
    })
    public ResponseEntity<OrderDTO> updatePaymentStatus(
            @ApiParam(value = "ID of the order to update", required = true)
            @PathVariable Long orderId,
            @ApiParam(value = "New payment status", required = true, example = "PAID")
            @RequestParam String paymentStatus) {
        
        OrderDTO updatedOrder = orderService.updatePaymentStatus(orderId, paymentStatus);
        return ResponseEntity.ok(updatedOrder);
    }

    @PostMapping("/{orderId}/cancel")
    @PreAuthorize("hasRole('USER')")
    @ApiOperation(value = "Cancel an order", response = OrderDTO.class)
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Order cancelled"),
        @ApiResponse(code = 400, message = "Cannot cancel order"),
        @ApiResponse(code = 401, message = "Not authenticated"),
        @ApiResponse(code = 403, message = "Not authorized"),
        @ApiResponse(code = 404, message = "Order not found")
    })
    public ResponseEntity<OrderDTO> cancelOrder(
            @ApiParam(value = "ID of the order to cancel", required = true)
            @PathVariable Long orderId) {
        
        Long userId = getCurrentUserId();
        OrderDTO cancelledOrder = orderService.cancelOrder(orderId, userId);
        return ResponseEntity.ok(cancelledOrder);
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
