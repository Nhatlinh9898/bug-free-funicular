package com.ecommerce.service.restaurant.impl;

import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.restaurant.*;
import com.ecommerce.repository.restaurant.OrderItemRepository;
import com.ecommerce.repository.restaurant.OrderRepository;
import com.ecommerce.service.restaurant.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    @Autowired
    public OrderServiceImpl(OrderRepository orderRepository, 
                          OrderItemRepository orderItemRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findAllByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findAllByRestaurantId(Long restaurantId) {
        return orderRepository.findByRestaurantId(restaurantId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Order> findAllByRestaurantId(Long restaurantId, Pageable pageable) {
        return orderRepository.findByRestaurantId(restaurantId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findRestaurantOrdersInDateRange(Long restaurantId, LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.findByRestaurantAndDateRange(restaurantId, startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findUserOrdersInDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.findByUserAndDateRange(userId, startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findOrdersByStatus(Long restaurantId, Order.OrderStatus status) {
        return orderRepository.findByRestaurantAndStatus(restaurantId, status, Pageable.unpaged()).getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findActiveOrders(Long restaurantId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneHourAgo = now.minusHours(1);
        return orderRepository.findByRestaurantAndStatus(
            restaurantId, 
            Order.OrderStatus.CONFIRMED, 
            Pageable.unpaged()
        ).getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }

    @Override
    @Transactional
    public Order save(Order order) {
        // Set order time to now if not set
        if (order.getOrderTime() == null) {
            order.setOrderTime(LocalDateTime.now());
        }
        
        // Set initial status if not set
        if (order.getStatus() == null) {
            order.setStatus(Order.OrderStatus.PENDING);
        }
        
        // Calculate and set total amount
        order.calculateTotalAmount();
        
        // Save the order first to get the ID
        Order savedOrder = orderRepository.save(order);
        
        // Process order items
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            for (OrderItem item : order.getItems()) {
                item.setOrder(savedOrder);
                orderItemRepository.save(item);
            }
        }
        
        return savedOrder;
    }

    @Override
    @Transactional
    public Order update(Order order) {
        if (!orderRepository.existsById(order.getId())) {
            throw new ResourceNotFoundException("Order not found with id: " + order.getId());
        }
        
        // Recalculate total amount if items were modified
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            order.calculateTotalAmount();
        }
        
        return orderRepository.save(order);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Order not found with id: " + id);
        }
        
        // First delete all order items
        orderItemRepository.deleteByOrderId(id);
        
        // Then delete the order
        orderRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return orderRepository.existsById(id);
    }

    @Override
    @Transactional
    public void updateOrderStatus(Long id, Order.OrderStatus status) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        
        // Update status
        order.setStatus(status);
        
        // Update status time based on the new status
        LocalDateTime now = LocalDateTime.now();
        switch (status) {
            case CONFIRMED:
                order.setConfirmedTime(now);
                break;
            case PREPARING:
                order.setPreparingTime(now);
                break;
            case READY:
                order.setReadyTime(now);
                break;
            case COMPLETED:
                order.setCompletedTime(now);
                break;
            case CANCELLED:
                order.setCancelledTime(now);
                break;
        }
        
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public void cancelOrder(Long id, String cancellationReason) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        
        // Only allow cancelling if order is not already completed or cancelled
        if (order.getStatus() == Order.OrderStatus.COMPLETED) {
            throw new IllegalStateException("Cannot cancel an already completed order");
        }
        
        if (order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new IllegalStateException("Order is already cancelled");
        }
        
        // Update order status and cancellation reason
        order.setStatus(Order.OrderStatus.CANCELLED);
        order.setCancellationReason(cancellationReason);
        order.setCancelledTime(LocalDateTime.now());
        
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public void completeOrder(Long id, LocalDateTime completionTime) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        
        // Update order status and completion time
        order.setStatus(Order.OrderStatus.COMPLETED);
        order.setCompletedTime(completionTime != null ? completionTime : LocalDateTime.now());
        
        orderRepository.save(order);
    }

    @Override
    @Transactional(readOnly = true)
    public double calculateOrderTotal(Long orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        
        double total = 0.0;
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                total += item.getTotalPrice();
            }
        }
        
        // Apply tax and discount if any
        if (order.getTaxAmount() != null) {
            total += order.getTaxAmount();
        }
        
        if (order.getDiscountAmount() != null) {
            total -= order.getDiscountAmount();
        }
        
        return Math.max(0, total); // Ensure total is not negative
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderItem> getOrderItems(Long orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new ResourceNotFoundException("Order not found with id: " + orderId);
        }
        return orderItemRepository.findByOrderId(orderId);
    }

    @Override
    @Transactional
    public OrderItem addOrderItem(Long orderId, OrderItem orderItem) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        
        // Only allow adding items to PENDING or CONFIRMED orders
        if (order.getStatus() != Order.OrderStatus.PENDING && 
            order.getStatus() != Order.OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Cannot add items to an order with status: " + order.getStatus());
        }
        
        // Set the order reference
        orderItem.setOrder(order);
        
        // Calculate total price if not set
        if (orderItem.getUnitPrice() != null && orderItem.getQuantity() > 0) {
            orderItem.setTotalPrice(orderItem.getUnitPrice() * orderItem.getQuantity());
        }
        
        // Save the order item
        OrderItem savedItem = orderItemRepository.save(orderItem);
        
        // Update order total
        order.calculateTotalAmount();
        orderRepository.save(order);
        
        return savedItem;
    }

    @Override
    @Transactional
    public void removeOrderItem(Long orderId, Long itemId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        
        // Only allow removing items from PENDING or CONFIRMED orders
        if (order.getStatus() != Order.OrderStatus.PENDING && 
            order.getStatus() != Order.OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Cannot remove items from an order with status: " + order.getStatus());
        }
        
        // Check if the item belongs to the order
        OrderItem item = orderItemRepository.findById(itemId)
            .orElseThrow(() -> new ResourceNotFoundException("Order item not found with id: " + itemId));
            
        if (!item.getOrder().getId().equals(orderId)) {
            throw new IllegalArgumentException("Order item does not belong to the specified order");
        }
        
        // Delete the item
        orderItemRepository.deleteById(itemId);
        
        // Update order total
        order.calculateTotalAmount();
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public void updateOrderItemQuantity(Long orderId, Long itemId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        
        // Only allow updating items in PENDING or CONFIRMED orders
        if (order.getStatus() != Order.OrderStatus.PENDING && 
            order.getStatus() != Order.OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Cannot update items in an order with status: " + order.getStatus());
        }
        
        // Check if the item belongs to the order
        OrderItem item = orderItemRepository.findById(itemId)
            .orElseThrow(() -> new ResourceNotFoundException("Order item not found with id: " + itemId));
            
        if (!item.getOrder().getId().equals(orderId)) {
            throw new IllegalArgumentException("Order item does not belong to the specified order");
        }
        
        // Update quantity and total price
        item.setQuantity(quantity);
        item.setTotalPrice(item.getUnitPrice() * quantity);
        orderItemRepository.save(item);
        
        // Update order total
        order.calculateTotalAmount();
        orderRepository.save(order);
    }
}
