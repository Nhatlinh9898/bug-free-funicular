package com.ecommerce.service.restaurant.impl;

import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.restaurant.MenuItem;
import com.ecommerce.model.restaurant.Order;
import com.ecommerce.model.restaurant.OrderItem;
import com.ecommerce.repository.restaurant.MenuItemRepository;
import com.ecommerce.repository.restaurant.OrderItemRepository;
import com.ecommerce.repository.restaurant.OrderRepository;
import com.ecommerce.service.restaurant.OrderItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class OrderItemServiceImpl implements OrderItemService {

    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;

    @Autowired
    public OrderItemServiceImpl(OrderItemRepository orderItemRepository,
                              OrderRepository orderRepository,
                              MenuItemRepository menuItemRepository) {
        this.orderItemRepository = orderItemRepository;
        this.orderRepository = orderRepository;
        this.menuItemRepository = menuItemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderItem> findAllByOrderId(Long orderId) {
        return orderItemRepository.findByOrderId(orderId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OrderItem> findById(Long id) {
        return orderItemRepository.findById(id);
    }

    @Override
    @Transactional
    public OrderItem save(OrderItem orderItem) {
        // Validate that the referenced order exists
        if (orderItem.getOrder() == null || orderItem.getOrder().getId() == null) {
            throw new IllegalArgumentException("Order item must be associated with an order");
        }
        
        Order order = orderRepository.findById(orderItem.getOrder().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderItem.getOrder().getId()));
        
        // Only allow adding items to PENDING or CONFIRMED orders
        if (order.getStatus() != Order.OrderStatus.PENDING && 
            order.getStatus() != Order.OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Cannot add items to an order with status: " + order.getStatus());
        }
        
        // Set the order reference
        orderItem.setOrder(order);
        
        // If menu item is provided, set the unit price from it
        if (orderItem.getMenuItem() != null && orderItem.getMenuItem().getId() != null) {
            MenuItem menuItem = menuItemRepository.findById(orderItem.getMenuItem().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + orderItem.getMenuItem().getId()));
            
            // Set unit price if not provided
            if (orderItem.getUnitPrice() == null) {
                orderItem.setUnitPrice(menuItem.getPrice());
            }
            
            // Set name if not provided
            if (orderItem.getItemName() == null) {
                orderItem.setItemName(menuItem.getName());
            }
        }
        
        // Calculate total price if not set
        if (orderItem.getUnitPrice() != null && orderItem.getQuantity() > 0) {
            orderItem.setTotalPrice(orderItem.getUnitPrice() * orderItem.getQuantity());
        }
        
        // Set default status if not set
        if (orderItem.getStatus() == null) {
            orderItem.setStatus(OrderItem.OrderItemStatus.RECEIVED);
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
    public OrderItem update(OrderItem orderItem) {
        if (orderItem.getId() == null) {
            throw new IllegalArgumentException("Order item ID must not be null for update");
        }
        
        // Check if the order item exists
        OrderItem existingItem = orderItemRepository.findById(orderItem.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Order item not found with id: " + orderItem.getId()));
        
        // Get the associated order
        Order order = existingItem.getOrder();
        
        // Only allow updating items in PENDING or CONFIRMED orders
        if (order.getStatus() != Order.OrderStatus.PENDING && 
            order.getStatus() != Order.OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Cannot update items in an order with status: " + order.getStatus());
        }
        
        // Update fields that are allowed to be modified
        if (orderItem.getQuantity() > 0) {
            existingItem.setQuantity(orderItem.getQuantity());
        }
        
        if (orderItem.getSpecialInstructions() != null) {
            existingItem.setSpecialInstructions(orderItem.getSpecialInstructions());
        }
        
        if (orderItem.getStatus() != null) {
            existingItem.setStatus(orderItem.getStatus());
        }
        
        // Recalculate total price
        existingItem.setTotalPrice(existingItem.getUnitPrice() * existingItem.getQuantity());
        
        // Save the updated item
        OrderItem updatedItem = orderItemRepository.save(existingItem);
        
        // Update order total
        order.calculateTotalAmount();
        orderRepository.save(order);
        
        return updatedItem;
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        OrderItem orderItem = orderItemRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order item not found with id: " + id));
        
        // Get the associated order
        Order order = orderItem.getOrder();
        
        // Only allow deleting items from PENDING or CONFIRMED orders
        if (order.getStatus() != Order.OrderStatus.PENDING && 
            order.getStatus() != Order.OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Cannot delete items from an order with status: " + order.getStatus());
        }
        
        // Delete the order item
        orderItemRepository.deleteById(id);
        
        // Update order total
        order.calculateTotalAmount();
        orderRepository.save(order);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return orderItemRepository.existsById(id);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, OrderItem.OrderItemStatus status) {
        OrderItem orderItem = orderItemRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order item not found with id: " + id));
        
        // Update status
        orderItem.setStatus(status);
        orderItemRepository.save(orderItem);
    }

    @Override
    @Transactional
    public void updateSpecialInstructions(Long id, String specialInstructions) {
        OrderItem orderItem = orderItemRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order item not found with id: " + id));
        
        // Only allow updating special instructions for items in PENDING or CONFIRMED orders
        Order order = orderItem.getOrder();
        if (order.getStatus() != Order.OrderStatus.PENDING && 
            order.getStatus() != Order.OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Cannot update items in an order with status: " + order.getStatus());
        }
        
        // Update special instructions
        orderItem.setSpecialInstructions(specialInstructions);
        orderItemRepository.save(orderItem);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderItem> findByMenuItemId(Long menuItemId) {
        return orderItemRepository.findByMenuItemId(menuItemId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderItem> findByStatus(OrderItem.OrderItemStatus status) {
        return orderItemRepository.findByStatus(status);
    }
}
