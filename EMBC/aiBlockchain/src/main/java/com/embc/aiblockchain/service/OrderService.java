package com.embc.aiblockchain.service;

import com.embc.aiblockchain.dto.OrderDTO;
import com.embc.aiblockchain.dto.OrderItemDTO;
import com.embc.aiblockchain.exception.InsufficientStockException;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.model.*;
import com.embc.aiblockchain.repository.*;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ModelMapper modelMapper;
    private final ProductService productService;

    /**
     * Place a new order from cart
     */
    @Transactional
    public OrderDTO placeOrder(Long userId, OrderDTO orderDTO) {
        // Get user cart with items
        Cart cart = cartRepository.findByUserIdWithItemsAndProducts(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Cart not found or empty"));
        
        if (cart.getItems().isEmpty()) {
            throw new IllegalStateException("Cannot place order with empty cart");
        }
        
        // Create new order
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setUser(cart.getUser());
        order.setStatus(Order.OrderStatus.PENDING);
        order.setPaymentStatus(Order.PaymentStatus.PENDING);
        
        // Set addresses and other details from DTO
        order.setShippingAddress(orderDTO.getShippingAddress());
        order.setBillingAddress(orderDTO.getBillingAddress());
        order.setCustomerNote(orderDTO.getCustomerNote());
        order.setPaymentMethod(orderDTO.getPaymentMethod());
        
        // Process order items and calculate totals
        processOrderItems(order, cart);
        
        // Save the order
        Order savedOrder = orderRepository.save(order);
        
        // Clear the cart after successful order
        cart.getItems().clear();
        cartItemRepository.deleteByCartId(cart.getId());
        
        return convertToDTO(savedOrder);
    }
    
    /**
     * Process order items and calculate order totals
     */
    private void processOrderItems(Order order, Cart cart) {
        BigDecimal subtotal = BigDecimal.ZERO;
        
        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            int quantity = cartItem.getQuantity();
            
            // Check product availability
            if (product.getStockQuantity() < quantity) {
                throw new InsufficientStockException(
                    String.format("Insufficient stock for product: %s. Available: %d, Requested: %d",
                        product.getName(), product.getStockQuantity(), quantity));
            }
            
            // Create order item
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setProductName(product.getName());
            orderItem.setProductDescription(product.getDescription());
            orderItem.setProductSku(product.getSku());
            orderItem.setProductImageUrl(product.getImageUrl());
            orderItem.setQuantity(quantity);
            orderItem.setUnitPrice(cartItem.getUnitPrice());
            
            // Calculate item total
            BigDecimal itemTotal = orderItem.getUnitPrice().multiply(BigDecimal.valueOf(quantity));
            orderItem.setTotalPrice(itemTotal);
            
            // Add to order
            order.getItems().add(orderItem);
            
            // Update subtotal
            subtotal = subtotal.add(itemTotal);
            
            // Update product stock
            product.setStockQuantity(product.getStockQuantity() - quantity);
            productRepository.save(product);
        }
        
        // Calculate order totals
        order.setSubtotal(subtotal);
        
        // Apply shipping cost, tax, discounts, etc.
        // This is simplified - in a real app, you'd have more complex logic here
        BigDecimal tax = calculateTax(subtotal);
        BigDecimal shipping = calculateShipping(order);
        
        order.setTaxAmount(tax);
        order.setShippingCost(shipping);
        order.setTotal(subtotal.add(tax).add(shipping));
    }
    
    /**
     * Get order by ID
     */
    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long orderId, Long userId) {
        Order order = orderRepository.findByIdAndUserIdWithItemsAndProducts(orderId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        return convertToDTO(order);
    }
    
    /**
     * Get all orders for a user with pagination
     */
    @Transactional(readOnly = true)
    public Page<OrderDTO> getUserOrders(Long userId, Pageable pageable) {
        return orderRepository.findByUserId(userId, pageable)
            .map(this::convertToDTO);
    }
    
    /**
     * Get all orders with pagination (admin only)
     */
    @Transactional(readOnly = true)
    public Page<OrderDTO> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable)
            .map(this::convertToDTO);
    }
    
    /**
     * Update order status
     */
    @Transactional
    public OrderDTO updateOrderStatus(Long orderId, Order.OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        
        // Validate status transition
        if (order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new IllegalStateException("Cannot update status of a cancelled order");
        }
        
        if (order.getStatus() == Order.OrderStatus.DELIVERED) {
            throw new IllegalStateException("Cannot update status of a delivered order");
        }
        
        order.setStatus(newStatus);
        
        // Update timestamps based on status
        switch (newStatus) {
            case PROCESSING:
                order.setUpdatedAt(LocalDateTime.now());
                break;
            case SHIPPED:
                order.setShippedAt(LocalDateTime.now());
                break;
            case DELIVERED:
                order.setDeliveredAt(LocalDateTime.now());
                break;
            case CANCELLED:
                order.setCancelledAt(LocalDateTime.now());
                // Restore product stock if order is cancelled
                restoreProductStock(order);
                break;
        }
        
        Order updatedOrder = orderRepository.save(order);
        return convertToDTO(updatedOrder);
    }
    
    /**
     * Update payment status
     */
    @Transactional
    public OrderDTO updatePaymentStatus(Long orderId, Order.PaymentStatus newStatus) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        
        order.setPaymentStatus(newStatus);
        
        if (newStatus == Order.PaymentStatus.PAID) {
            order.setPaidAt(LocalDateTime.now());
        }
        
        Order updatedOrder = orderRepository.save(order);
        return convertToDTO(updatedOrder);
    }
    
    /**
     * Cancel an order
     */
    @Transactional
    public OrderDTO cancelOrder(Long orderId, Long userId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        
        if (order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new IllegalStateException("Order is already cancelled");
        }
        
        if (!order.canBeCancelled()) {
            throw new IllegalStateException("Order cannot be cancelled in its current status: " + order.getStatus());
        }
        
        order.setStatus(Order.OrderStatus.CANCELLED);
        order.setCancelledAt(LocalDateTime.now());
        
        // Restore product stock
        restoreProductStock(order);
        
        Order cancelledOrder = orderRepository.save(order);
        return convertToDTO(cancelledOrder);
    }
    
    /**
     * Restore product stock when an order is cancelled
     */
    private void restoreProductStock(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            if (product != null) {
                product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
                productRepository.save(product);
            }
        }
    }
    
    /**
     * Generate a unique order number
     */
    private String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    /**
     * Calculate tax for an order (simplified)
     */
    private BigDecimal calculateTax(BigDecimal subtotal) {
        // In a real app, this would be more complex and possibly involve tax services
        final BigDecimal TAX_RATE = new BigDecimal("0.10"); // 10% tax
        return subtotal.multiply(TAX_RATE);
    }
    
    /**
     * Calculate shipping cost (simplified)
     */
    private BigDecimal calculateShipping(Order order) {
        // In a real app, this would involve shipping services and address validation
        return new BigDecimal("9.99"); // Flat rate shipping
    }
    
    /**
     * Convert Order entity to DTO
     */
    private OrderDTO convertToDTO(Order order) {
        OrderDTO orderDTO = modelMapper.map(order, OrderDTO.class);
        orderDTO.setUserId(order.getUser().getId());
        
        // Map order items
        List<OrderItemDTO> itemDTOs = order.getItems().stream()
            .map(this::convertToOrderItemDTO)
            .collect(Collectors.toList());
        
        orderDTO.setItems(itemDTOs);
        orderDTO.recalculateTotals();
        
        return orderDTO;
    }
    
    /**
     * Convert OrderItem entity to DTO
     */
    private OrderItemDTO convertToOrderItemDTO(OrderItem orderItem) {
        OrderItemDTO dto = modelMapper.map(orderItem, OrderItemDTO.class);
        dto.setProductId(orderItem.getProduct().getId());
        dto.setProductName(orderItem.getProductName());
        dto.setProductDescription(orderItem.getProductDescription());
        dto.setProductSku(orderItem.getProductSku());
        dto.setProductImageUrl(orderItem.getProductImageUrl());
        return dto;
    }
}
