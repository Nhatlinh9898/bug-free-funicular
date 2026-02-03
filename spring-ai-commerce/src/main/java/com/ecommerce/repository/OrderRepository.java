package com.ecommerce.repository;

import com.ecommerce.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    // Find orders by user ID
    List<Order> findByUserId(Long userId);
    
    // Find orders by status
    List<Order> findByStatus(String status);
    
    // Find orders by date range
    List<Order> findByCreatedAtBetween(java.util.Date startDate, java.util.Date endDate);
    
    // Find orders by total amount range
    List<Order> findByTotalAmountBetween(Double minAmount, Double maxAmount);
    
    // Find order by tracking number
    Optional<Order> findByTrackingNumber(String trackingNumber);
    
    // Count orders by user
    long countByUserId(Long userId);
    
    // Find orders by payment status
    List<Order> findByPaymentStatus(String paymentStatus);
    
    // Find orders by delivery status
    List<Order> findByDeliveryStatus(String deliveryStatus);
}