package com.ecommerce.service.restaurant;

import com.ecommerce.model.restaurant.OrderItem;

import java.util.List;
import java.util.Optional;

public interface OrderItemService {
    List<OrderItem> findAllByOrderId(Long orderId);
    Optional<OrderItem> findById(Long id);
    OrderItem save(OrderItem orderItem);
    OrderItem update(OrderItem orderItem);
    void deleteById(Long id);
    boolean existsById(Long id);
    void updateStatus(Long id, OrderItem.OrderItemStatus status);
    void updateSpecialInstructions(Long id, String specialInstructions);
    List<OrderItem> findByMenuItemId(Long menuItemId);
    List<OrderItem> findByStatus(OrderItem.OrderItemStatus status);
}
