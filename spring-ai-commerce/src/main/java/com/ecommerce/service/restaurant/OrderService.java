package com.ecommerce.service.restaurant;

import com.ecommerce.model.restaurant.Order;
import com.ecommerce.model.restaurant.OrderItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderService {
    List<Order> findAllByUserId(Long userId);
    List<Order> findAllByRestaurantId(Long restaurantId);
    Page<Order> findAllByRestaurantId(Long restaurantId, Pageable pageable);
    List<Order> findRestaurantOrdersInDateRange(Long restaurantId, LocalDateTime startDate, LocalDateTime endDate);
    List<Order> findUserOrdersInDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate);
    List<Order> findOrdersByStatus(Long restaurantId, Order.OrderStatus status);
    List<Order> findActiveOrders(Long restaurantId);
    Optional<Order> findById(Long id);
    Order save(Order order);
    Order update(Order order);
    void deleteById(Long id);
    boolean existsById(Long id);
    void updateOrderStatus(Long id, Order.OrderStatus status);
    void cancelOrder(Long id, String cancellationReason);
    void completeOrder(Long id, LocalDateTime completionTime);
    double calculateOrderTotal(Long orderId);
    List<OrderItem> getOrderItems(Long orderId);
    OrderItem addOrderItem(Long orderId, OrderItem orderItem);
    void removeOrderItem(Long orderId, Long itemId);
    void updateOrderItemQuantity(Long orderId, Long itemId, int quantity);
}
